# GitHub Device Flow Setup Guide

GitJot uses GitHub OAuth Device Flow. This avoids embedding a client secret in the app.

## 1. Register a GitHub OAuth App

1. Go to **GitHub Settings**: https://github.com/settings/developers
2. Click **OAuth Apps** in the left sidebar
3. Click **New OAuth App**
4. Fill in:
   - **Application name**: `GitJot` (or your preferred name)
   - **Homepage URL**: `http://localhost`
   - **Authorization callback URL**: any valid URL (not used by device flow)
5. Click **Register application**
6. Open the new OAuth app settings page and enable **Device Flow**

## 2. Copy the Client ID

From your OAuth app page, copy the **Client ID**.

Client secret is not required for GitJot's device flow.

## 3. Add Client ID to `local.properties`

```properties
github.client.id=YOUR_CLIENT_ID_HERE
```

## 4. Sync and Build

1. Sync Gradle in Android Studio
2. Build and run: `./gradlew clean assembleDebug`

## 5. Login Flow in App

1. Open GitJot
2. Tap **Login with GitHub**
3. GitJot requests a device code and shows:
   - Verification URL
   - User code
4. Tap **Open GitHub Verification**
5. Enter the user code in your browser
6. Once approved, GitJot finishes login automatically

## Troubleshooting

### "GitHub login is unavailable"
- Ensure `github.client.id` is set in `local.properties`
- Re-sync Gradle and rebuild

### "Failed to start GitHub device flow"
- Confirm your client ID is valid
- Confirm **Device Flow** is enabled in your GitHub OAuth app settings
- Check internet connectivity

### "GitHub login code expired"
- Start login again in the app
- Device codes expire quickly by design

### "GitHub login was cancelled"
- Authorization was denied in browser
- Start login again and approve access

### Testing without GitHub credentials
- Use **Mock Login (Development)**

## Security Notes

- Do not commit `local.properties` (already gitignored)
- GitJot no longer requires or uses a client secret
- Access tokens are stored via `TokenManager` in app storage
