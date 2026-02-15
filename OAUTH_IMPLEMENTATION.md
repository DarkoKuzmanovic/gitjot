# OAuth Implementation Summary

## Current Authentication Model

GitJot now uses **GitHub OAuth Device Flow**.

- Real login uses `client_id` only
- No client secret is embedded in the Android app
- Browser callback deep link is no longer required
- Mock login remains available for development

## What Changed

### API and DTO

1. `app/src/main/java/com/gitjot/data/remote/api/GitHubOAuthApi.kt`
   - Added `requestDeviceCode(...)`
   - Added `pollDeviceToken(...)`
   - Uses `application/x-www-form-urlencoded` fields with `Accept: application/json`

2. `app/src/main/java/com/gitjot/data/remote/dto/OAuthTokenDto.kt`
   - Replaced auth-code DTOs with device-flow response DTOs:
     - `DeviceCodeResponse`
     - `DeviceTokenResponse`

### Login Flow

3. `app/src/main/java/com/gitjot/ui/auth/LoginViewModel.kt`
   - Added `startGitHubLogin()`:
     - requests device code
     - exposes `AwaitingDeviceAuthorization` state with user code + verification URL
   - Added polling loop for token retrieval:
     - handles `authorization_pending`
     - handles `slow_down`
     - handles expiry/deny/error states
   - On success:
     - stores token
     - fetches current GitHub user
     - persists user
     - emits `LoginState.Success`
   - Added `cancelGitHubLogin()`

4. `app/src/main/java/com/gitjot/ui/auth/LoginScreen.kt`
   - "Login with GitHub" now starts device flow
   - Displays user code + verification instructions
   - Opens verification URL in browser
   - Supports cancel during pending auth

### Build Configuration

5. `app/build.gradle.kts`
   - Keeps only `github.client.id`
   - Adds `BuildConfig.ENABLE_GITHUB_DEVICE_FLOW`
   - Removes dependency on client secret build fields

### Activity/Manifest Cleanup

6. `app/src/main/java/com/gitjot/ui/MainActivity.kt`
   - Removed OAuth callback intent handling

7. `app/src/main/AndroidManifest.xml`
   - Removed `gitjot://oauth/callback` deep-link intent filter

## Security Impact

- Eliminates embedded client secret risk in app binaries
- Keeps auth token handling in existing `TokenManager`
- Keeps mock mode for local/testing workflows

## Notes

- Device flow still requires users to approve in browser
- App polls GitHub until approved/denied/expired
- Optional enhancement: show countdown timer and one-tap copy for user code
