# 🚀 Production Deployment Guide for Instagram OAuth Backend (`server/`)

This comprehensive guide walks you through deploying the standalone Node.js Express OAuth backend located in the `server/` directory to **Google Cloud Run**, **Render**, and **Railway**.

---

## ⚠️ CRITICAL NOTICE: REAL PRODUCTION URLS & PLACEHOLDERS

> [!IMPORTANT]
> **Do NOT use placeholder domains like `your-domain.com` or custom URI schemes (`igtracker://`) inside `META_REDIRECT_URI`.**
> 
> Meta/Instagram OAuth 2.0 strictly validates the `redirect_uri` against the **Valid OAuth Redirect URIs** list in the Meta Developer Dashboard.
> 1. Deploy the backend service first to obtain your assigned public HTTPS URL (e.g., `https://instagram-oauth-backend-xxxxx.a.run.app` or `https://my-service.onrender.com`).
> 2. Set `META_REDIRECT_URI` to `https://[YOUR-ACTUAL-ASSIGNED-DOMAIN]/api/auth/instagram/callback`.
> 3. Copy and paste the exact identical URL into the **Valid OAuth Redirect URIs** setting in your Meta Developer Dashboard.

---

## 🏗️ Architecture & Authentication Flow

```
[Android App (Custom Tabs)]
         │
         ▼ 1. User taps "Instagram ile Giriş Yap" -> opens backend authorization endpoint
[Deployed HTTPS Backend (/api/auth/instagram/authorize)]
         │
         ▼ 2. Redirects to official Meta Instagram Login page
[Meta Instagram Business Login Page (www.instagram.com/oauth/authorize)]
         │ (User enters credentials and grants business permissions)
         ▼ 3. Meta redirects back with authorization code & state
[Deployed HTTPS Backend (/api/auth/instagram/callback)]
         │ (Server exchanges code for access token & creates a 1-time single-use ticket)
         ▼ 4. Server redirects to Android Deep Link with ticket
[Android App (MainActivity - igtracker://oauth-callback?ticket=...)]
         │
         ▼ 5. App exchanges 1-time ticket for user data via secure HTTPS POST
[Deployed HTTPS Backend (/api/auth/instagram/exchange-ticket)]
         │
         ▼ 6. Account authenticated & metrics loaded into Room Database
[Android App Dashboard]
```

---

## 🔑 Required Environment Variables

Configure these environment variables in your cloud hosting provider:

| Variable Name | Description | Example / Value |
| :--- | :--- | :--- |
| `META_CLIENT_ID` | Instagram App ID from Meta Developers | `123456789012345` (Numeric ID) |
| `META_CLIENT_SECRET` | Instagram App Secret from Meta Developers | `a1b2c3d4e5f6...` (Kept secret on server only) |
| `META_REDIRECT_URI` | **Exact** HTTPS callback URL of your deployed server | `https://[DEPLOYED-DOMAIN]/api/auth/instagram/callback` |
| `ANDROID_RETURN_URI` | Deep link URL registered in AndroidManifest.xml | `igtracker://oauth-callback` |
| `SESSION_SECRET` | Secret key for signing CSRF session cookies (optional) | `random-32-byte-hex-string` |
| `PORT` | Listening port for the Express HTTP server | `8080` (or automatically assigned by cloud host) |

---

## 🌐 1. Deploying to Google Cloud Run (Recommended)

Google Cloud Run provides fully managed serverless containers with automated SSL/TLS certificates and global scalability.

### Prerequisites:
- A Google Cloud Platform (GCP) account with an active project
- Google Cloud SDK (`gcloud` CLI) installed and authenticated (`gcloud auth login`)

### Step-by-Step Instructions:

1. **Set your GCP Project**:
   ```bash
   gcloud config set project [YOUR_GCP_PROJECT_ID]
   ```

2. **Enable Cloud Run & Artifact Registry APIs**:
   ```bash
   gcloud services enable run.googleapis.com artifactregistry.googleapis.com
   ```

3. **Deploy the `server/` Directory**:
   From your repository root, navigate into `server/` and run:
   ```bash
   cd server
   gcloud run deploy instagram-oauth-backend \
     --source . \
     --region europe-west1 \
     --allow-unauthenticated \
     --port 8080 \
     --set-env-vars META_CLIENT_ID="[YOUR_META_CLIENT_ID]",META_CLIENT_SECRET="[YOUR_META_CLIENT_SECRET]",ANDROID_RETURN_URI="igtracker://oauth-callback"
   ```

4. **Retrieve Your Live Assigned URL**:
   When the deployment finishes, Cloud Run will print the Service URL:
   ```
   Service URL: https://instagram-oauth-backend-1234567890.europe-west1.run.app
   ```

5. **Update `META_REDIRECT_URI` with the Live URL**:
   ```bash
   gcloud run services update instagram-oauth-backend \
     --region europe-west1 \
     --update-env-vars META_REDIRECT_URI="https://instagram-oauth-backend-1234567890.europe-west1.run.app/api/auth/instagram/callback"
   ```

---

## 🌐 2. Deploying to Render.com

Render offers effortless Git-connected web service hosting with automatic HTTPS.

### Step-by-Step Instructions:

1. Push your project code to GitHub or GitLab.
2. Log in to [Render Dashboard](https://dashboard.render.com/).
3. Click **New +** -> **Web Service**.
4. Select your repository and configure:
   - **Name**: `instagram-oauth-backend`
   - **Region**: Frankfurt (EU) or Oregon (US)
   - **Branch**: `main`
   - **Root Directory**: `server`
   - **Runtime**: `Node`
   - **Build Command**: `npm install`
   - **Start Command**: `npm start`
5. Under **Environment Variables**, add:
   - `META_CLIENT_ID` = `[YOUR_META_APP_ID]`
   - `META_CLIENT_SECRET` = `[YOUR_META_APP_SECRET]`
   - `ANDROID_RETURN_URI` = `igtracker://oauth-callback`
   - `META_REDIRECT_URI` = `https://instagram-oauth-backend.onrender.com/api/auth/instagram/callback` *(replace with your actual Render service name)*
6. Click **Create Web Service**.
7. Once deployed, verify that the `META_REDIRECT_URI` matches your Render URL exactly.

---

## 🌐 3. Deploying to Railway.app

Railway provides one-click repository deployment with integrated environment management.

### Step-by-Step Instructions:

1. Log in to [Railway.app](https://railway.app) with your GitHub account.
2. Click **New Project** -> **Deploy from GitHub repo**.
3. Select your repository.
4. Go to **Settings** -> **Source**:
   - Set **Root Directory** to `/server`.
5. Go to **Variables** and add:
   - `META_CLIENT_ID`: `[YOUR_META_APP_ID]`
   - `META_CLIENT_SECRET`: `[YOUR_META_APP_SECRET]`
   - `ANDROID_RETURN_URI`: `igtracker://oauth-callback`
6. Go to **Settings** -> **Networking** and click **Generate Domain** to get a public URL (e.g., `https://instagram-oauth-production.up.railway.app`).
7. Add the `META_REDIRECT_URI` variable:
   - `META_REDIRECT_URI`: `https://[YOUR_RAILWAY_DOMAIN]/api/auth/instagram/callback`

---

## 🔑 Meta Developer Dashboard Configuration (MANDATORY)

Once your backend is live and you have your production callback URL:

1. Navigate to the [Meta for Developers Portal](https://developers.facebook.com/).
2. Select your App.
3. In the left navigation, click **Instagram** -> **API setup with Instagram Login** -> **Set up business login**.
4. Under **Valid OAuth Redirect URIs**, enter the exact public HTTPS callback URL:
   ```
   https://[YOUR-PRODUCTION-DOMAIN]/api/auth/instagram/callback
   ```
   *(Ensure character-for-character accuracy with no trailing slashes unless explicitly present in your server configuration).*
5. Under **Permissions**, verify `instagram_business_basic` is selected.
6. Click **Save Changes**.

---

## 🧪 Post-Deployment Verification

### 1. Check Service Health
Run a GET request against the health check endpoint:
```bash
curl https://[YOUR-PRODUCTION-DOMAIN]/api/auth/instagram/health
```

**Expected JSON Response (200 OK):**
```json
{
  "status": "ok",
  "instagramOAuth": true,
  "clientIdConfigured": true,
  "clientSecretConfigured": true,
  "redirectUriConfigured": true,
  "timestamp": "2026-08-17T17:55:00.000Z"
}
```

### 2. Verify Authorization Endpoint
Open in your browser:
```
https://[YOUR-PRODUCTION-DOMAIN]/api/auth/instagram/authorize
```
This should smoothly redirect to the official Meta Instagram Login page without parameter errors.

---

## 📱 Android App Connection

Once the backend is live:
1. In the Android App, open **OAuth Tanılama & HTTP 429 Durumu**.
2. If `META_REDIRECT_URI` is configured in `app/build.gradle.kts` (or AI Studio Secrets panel), the diagnostic badge will turn green (`✓ Public HTTPS Backend: Connected`).
3. Tap **Instagram ile Giriş Yap** to initiate the end-to-end authentication flow!
