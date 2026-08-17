/**
 * Instagram / Meta Business Login OAuth Backend Service
 * 
 * Secure authorization, state management, token exchange, and one-time ticket verification.
 */
require('dotenv').config();
const express = require('express');
const cors = require('cors');
const axios = require('axios');
const crypto = require('crypto');

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Configuration
const META_CLIENT_ID = (process.env.META_CLIENT_ID || '').trim();
const META_CLIENT_SECRET = (process.env.META_CLIENT_SECRET || '').trim();
const META_REDIRECT_URI = (process.env.META_REDIRECT_URI || '').trim();
const ANDROID_RETURN_URI = (process.env.ANDROID_RETURN_URI || 'igtracker://oauth-callback').trim();
const PORT = process.env.PORT || 8080;

// Security Stores (In-memory with TTL for state and one-time exchange tickets)
const stateStore = new Map();   // state -> { createdAt, expiresAt }
const ticketStore = new Map();  // ticket -> { createdAt, expiresAt, sessionData }

const STATE_TTL_MS = 10 * 60 * 1000;   // 10 minutes
const TICKET_TTL_MS = 3 * 60 * 1000;   // 3 minutes

// Periodic cleanup of expired entries
setInterval(() => {
    const now = Date.now();
    for (const [state, data] of stateStore.entries()) {
        if (now > data.expiresAt) stateStore.delete(state);
    }
    for (const [ticket, data] of ticketStore.entries()) {
        if (now > data.expiresAt) ticketStore.delete(ticket);
    }
}, 60 * 1000);

/**
 * 1. Health Check & Diagnostics
 * Exposes safe configuration flags without exposing secret keys or sensitive tokens.
 */
app.get('/api/auth/instagram/health', (req, res) => {
    const isClientIdConfigured = META_CLIENT_ID.length >= 6 && !META_CLIENT_ID.startsWith('PLACEHOLDER');
    const isSecretConfigured = META_CLIENT_SECRET.length >= 10 && !META_CLIENT_SECRET.startsWith('PLACEHOLDER');
    const isRedirectUriConfigured = META_REDIRECT_URI.startsWith('https://');

    return res.status(200).json({
        status: 'ok',
        instagramOAuth: isClientIdConfigured && isSecretConfigured && isRedirectUriConfigured,
        clientIdConfigured: isClientIdConfigured,
        clientSecretConfigured: isSecretConfigured,
        redirectUriConfigured: isRedirectUriConfigured,
        timestamp: new Date().toISOString()
    });
});

app.get('/health', (req, res) => {
    return res.status(200).json({ status: 'ok' });
});

/**
 * 2. Authorize Endpoint
 * Generates a cryptographically secure random CSRF state, caches it with TTL,
 * and redirects or responds with the official Meta Instagram authorization URL.
 */
app.get('/api/auth/instagram/authorize', (req, res) => {
    if (!META_CLIENT_ID || !META_REDIRECT_URI) {
        return res.status(500).json({
            error: 'CONFIG_ERROR',
            message: 'Instagram OAuth configuration missing on server (META_CLIENT_ID / META_REDIRECT_URI).'
        });
    }

    // Generate cryptographically secure random state (32 bytes url-safe base64)
    const state = crypto.randomBytes(32).toString('base64url');
    const now = Date.now();

    stateStore.set(state, {
        createdAt: now,
        expiresAt: now + STATE_TTL_MS
    });

    const params = new URLSearchParams({
        enable_fb_login: '0',
        force_authentication: '1',
        client_id: META_CLIENT_ID,
        redirect_uri: META_REDIRECT_URI,
        response_type: 'code',
        scope: 'instagram_business_basic',
        state: state
    });

    const authorizeUrl = `https://www.instagram.com/oauth/authorize?${params.toString()}`;

    // If request asks for JSON (Android API call), return URL; otherwise redirect browser
    if (req.headers.accept && req.headers.accept.includes('application/json')) {
        return res.json({
            authorizeUrl,
            state
        });
    }

    return res.redirect(authorizeUrl);
});

/**
 * 3. Official OAuth Callback Endpoint
 * Receives code & state from Meta OAuth.
 * Performs state verification, token exchange, user validation, and issues a short-lived one-time ticket.
 */
app.get('/api/auth/instagram/callback', async (req, res) => {
    const { code, state, error, error_reason, error_description } = req.query;

    // Handle user cancellation or Meta-side OAuth error
    if (error || !code) {
        const errorType = error === 'access_denied' ? 'OAUTH_CANCELED' : 'OAUTH_ERROR';
        const cleanDesc = encodeURIComponent(error_description || error_reason || 'Authorization rejected by user.');
        return res.redirect(`${ANDROID_RETURN_URI}?error=${errorType}&error_description=${cleanDesc}`);
    }

    // CSRF State Validation
    if (!state || !stateStore.has(state)) {
        return res.redirect(`${ANDROID_RETURN_URI}?error=INVALID_STATE&error_description=Security+state+mismatch+or+expired.`);
    }

    const stateData = stateStore.get(state);
    stateStore.delete(state); // One-time state consumption (anti-replay)

    if (Date.now() > stateData.expiresAt) {
        return res.redirect(`${ANDROID_RETURN_URI}?error=STATE_EXPIRED&error_description=Authorization+session+timed+out.`);
    }

    try {
        // Token Exchange (Confidential: client secret never leaves backend)
        const tokenParams = new URLSearchParams({
            client_id: META_CLIENT_ID,
            client_secret: META_CLIENT_SECRET,
            grant_type: 'authorization_code',
            redirect_uri: META_REDIRECT_URI,
            code: String(code).trim()
        });

        const tokenRes = await axios.post('https://api.instagram.com/oauth/access_token', tokenParams.toString(), {
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            timeout: 15000
        });

        const { access_token, user_id } = tokenRes.data;

        if (!access_token) {
            return res.redirect(`${ANDROID_RETURN_URI}?error=TOKEN_ERROR&error_description=No+access+token+received+from+Meta.`);
        }

        // Fetch & verify real account data via Instagram Graph API
        let username = '';
        let accountType = 'PERSONAL';
        try {
            const profileRes = await axios.get('https://graph.instagram.com/me', {
                params: {
                    fields: 'id,username,account_type',
                    access_token: access_token
                },
                timeout: 10000
            });
            username = profileRes.data.username || '';
            accountType = profileRes.data.account_type || 'PERSONAL';
        } catch (profileErr) {
            // If profile fetch fails, use user_id fallback without breaking auth
            username = `ig_user_${String(user_id).slice(-4)}`;
        }

        // Generate short-lived random one-time ticket
        const ticket = crypto.randomBytes(32).toString('base64url');
        const now = Date.now();

        ticketStore.set(ticket, {
            createdAt: now,
            expiresAt: now + TICKET_TTL_MS,
            sessionData: {
                userId: String(user_id),
                username: username,
                accountType: accountType,
                accessToken: access_token,
                authenticatedAt: new Date().toISOString()
            }
        });

        // Redirect safely back to Android App with ONE-TIME TICKET ONLY (No tokens/secrets in URL)
        const returnUrl = `${ANDROID_RETURN_URI}?ticket=${encodeURIComponent(ticket)}&userId=${encodeURIComponent(user_id)}&username=${encodeURIComponent(username)}`;
        return res.redirect(returnUrl);

    } catch (err) {
        const errorDetail = err.response?.data?.error_message || err.message || 'Token exchange failed';
        return res.redirect(`${ANDROID_RETURN_URI}?error=TOKEN_EXCHANGE_FAILED&error_description=${encodeURIComponent(errorDetail)}`);
    }
});

/**
 * 4. Ticket Exchange Endpoint (For Android App)
 * Android app sends the one-time ticket over HTTPS POST to retrieve session data.
 * Ticket is consumed immediately.
 */
app.post('/api/auth/instagram/exchange-ticket', (req, res) => {
    const { ticket } = req.body;

    if (!ticket || !ticketStore.has(ticket)) {
        return res.status(401).json({
            error: 'INVALID_TICKET',
            message: 'One-time ticket is invalid, already consumed, or expired.'
        });
    }

    const ticketData = ticketStore.get(ticket);
    ticketStore.delete(ticket); // Strict one-time consumption

    if (Date.now() > ticketData.expiresAt) {
        return res.status(401).json({
            error: 'TICKET_EXPIRED',
            message: 'One-time ticket has expired.'
        });
    }

    // Return authenticated profile data
    return res.status(200).json({
        success: true,
        user: {
            userId: ticketData.sessionData.userId,
            username: ticketData.sessionData.username,
            accountType: ticketData.sessionData.accountType,
            authenticatedAt: ticketData.sessionData.authenticatedAt
        },
        accessToken: ticketData.sessionData.accessToken
    });
});

app.listen(PORT, '0.0.0.0', () => {
    console.log(`[Instagram OAuth Service] Running on 0.0.0.0:${PORT}`);
});
