const assert = require('assert');
const http = require('http');

process.env.PORT = '8888';
process.env.META_CLIENT_ID = '1234567890';
process.env.META_CLIENT_SECRET = 'sample_secret_abcdef123456';
process.env.META_REDIRECT_URI = 'https://example.run.app/api/auth/instagram/callback';
process.env.ANDROID_RETURN_URI = 'igtracker://oauth-callback';

// Start server
require('./server.js');

setTimeout(() => {
    // Test 1: Health check
    http.get('http://localhost:8888/api/auth/instagram/health', (res) => {
        let rawData = '';
        res.on('data', (chunk) => { rawData += chunk; });
        res.on('end', () => {
            try {
                const parsed = JSON.parse(rawData);
                assert.strictEqual(parsed.status, 'ok');
                assert.strictEqual(parsed.instagramOAuth, true);
                assert.strictEqual(parsed.clientIdConfigured, true);
                assert.strictEqual(parsed.redirectUriConfigured, true);
                console.log('✓ Health check endpoint test passed');

                // Test 2: Authorize URL JSON endpoint
                const req = http.request({
                    hostname: 'localhost',
                    port: 8888,
                    path: '/api/auth/instagram/authorize',
                    headers: { 'Accept': 'application/json' }
                }, (authRes) => {
                    let authData = '';
                    authRes.on('data', (c) => { authData += c; });
                    authRes.on('end', () => {
                        const authJson = JSON.parse(authData);
                        assert.ok(authJson.authorizeUrl.includes('https://www.instagram.com/oauth/authorize'));
                        assert.ok(authJson.authorizeUrl.includes('client_id=1234567890'));
                        assert.ok(authJson.authorizeUrl.includes('scope=instagram_business_basic'));
                        assert.ok(authJson.authorizeUrl.includes('response_type=code'));
                        assert.ok(authJson.authorizeUrl.includes('enable_fb_login=0'));
                        assert.ok(authJson.state.length >= 20);
                        console.log('✓ Authorize endpoint test passed');
                        console.log('ALL SERVER TESTS PASSED SUCCESSFULLY');
                        process.exit(0);
                    });
                });
                req.end();
            } catch (e) {
                console.error('Test failed:', e);
                process.exit(1);
            }
        });
    }).on('error', (e) => {
        console.error('HTTP error:', e);
        process.exit(1);
    });
}, 500);
