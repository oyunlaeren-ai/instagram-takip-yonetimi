# Instagram / Meta Business Login HTTPS Backend Deployment Guide

This Node.js / Express backend provides a secure, token-safe OAuth 2.0 callback and token exchange service for the Instagram Tracker Android application.

---

## 📋 Architecture Overview

```
Android App
  │
  ├── 1. Opens /api/auth/instagram/authorize (via Android Custom Tabs)
  ▼
HTTPS Backend
  │
  ├── 2. Generates Cryptographic CSRF State (with TTL & Anti-Replay)
  ├── 3. Redirects to Meta OAuth (https://api.instagram.com/oauth/authorize)
  ▼
Official Instagram Login
  │
  ├── 4. User logs in & grants permissions (instagram_business_basic)
  ▼
HTTPS Backend Callback (/api/auth/instagram/callback)
  │
  ├── 5. Validates State (Anti-CSRF, TTL check, one-time consumption)
  ├── 6. Confidential Token Exchange (POST https://api.instagram.com/oauth/access_token)
  ├── 7. Verifies Real Instagram Profile (GET https://graph.instagram.com/me)
  ├── 8. Generates Random One-Time Exchange Ticket
  ├── 9. Redirects to Android Deep Link: igtracker://oauth-callback?ticket=...
  ▼
Android App
  │
  ├── 10. Receives Ticket & POSTs to /api/auth/instagram/exchange-ticket
  └── 11. Stores authenticated session & loads real account Dashboard
```

---

## 🚀 Step 1: Deploy Backend to Public HTTPS

Deploy this `server/` directory to any HTTPS cloud provider:

- **Google Cloud Run**:
  ```bash
  gcloud auth login
  gcloud config set project [YOUR_PROJECT_ID]
  gcloud run deploy instagram-oauth-backend \
    --source . \
    --region [YOUR_REGION, e.g. europe-west1] \
    --allow-unauthenticated \
    --set-env-vars META_CLIENT_ID="[YOUR_META_CLIENT_ID]",META_CLIENT_SECRET="[YOUR_META_CLIENT_SECRET]",META_REDIRECT_URI="https://[ASSIGNED_CLOUD_RUN_URL]/api/auth/instagram/callback",ANDROID_RETURN_URI="igtracker://oauth-callback"
  ```
- **Render / Railway / Fly.io / Vercel**:
  Connect your GitHub repository, set the root directory to `server/`, and configure the environment variables.

---

## ⚙️ Step 2: Configure Environment Variables

Set the following environment variables in your cloud provider's dashboard:

| Variable | Description | Example / Notes |
| :--- | :--- | :--- |
| `META_CLIENT_ID` | Instagram App ID from Meta Developers | Numeric ID (e.g., `123456789012345`) |
| `META_CLIENT_SECRET` | Instagram App Secret from Meta Developers | Confidentially stored on server |
| `META_REDIRECT_URI` | Public HTTPS callback URL | `https://[YOUR-DOMAIN]/api/auth/instagram/callback` |
| `ANDROID_RETURN_URI`| Deep link scheme for Android return | `igtracker://oauth-callback` |
| `PORT` | Server listening port | `process.env.PORT` or `8080` |

---

## 🌐 Step 3: Meta for Developers Setup

1. Open [Meta for Developers](https://developers.facebook.com/).
2. Select your App.
3. Navigate to **Instagram** -> **API setup with Instagram Login** -> **Business Login settings**.
4. In **Valid OAuth Redirect URIs**, enter the exact public HTTPS callback URL from your deployed backend:
   ```
   https://[YOUR-DEPLOYED-DOMAIN]/api/auth/instagram/callback
   ```
5. Permissions: Ensure `instagram_business_basic` is enabled.

---

## 🔍 Step 4: Health Check & Verification

Once deployed, verify your service by navigating to:
```
GET https://[YOUR-DEPLOYED-DOMAIN]/api/auth/instagram/health
```

Expected JSON response:
```json
{
  "status": "ok",
  "instagramOAuth": true,
  "clientIdConfigured": true,
  "clientSecretConfigured": true,
  "redirectUriConfigured": true
}
```

---

## ☁️ Cloud Run & Multi-Instance Architecture

- **Stateless Operation**: The backend runs on Node.js 20 with standard Express routing.
- **CSRF State & Tickets**: State and one-time tickets use TTL-expiring token structures with automatic memory eviction. For large horizontal auto-scaling clusters across multiple distinct regions/instances, configure a centralized Redis/Firestore cache for ticket validation.
- **No Secrets in APK**: Client Secret is kept exclusively on the server.
- **No Tokens in URL**: Access tokens are never passed inside Deep Link URLs.
- **One-Time Tickets**: Android receives only a short-lived, single-use ticket consumed via HTTPS POST.
- **CSRF & Replay Protection**: State parameter is verified and deleted immediately upon first use.
