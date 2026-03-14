## 2026-02-14 - Fix development backdoor bypass
**Vulnerability:** A mock login function intended for development was exposed in the production build via `LoginViewModel` and `LoginScreen`, allowing unauthenticated access to the application by using a mock token.
**Learning:** Development backdoors and mock authentication mechanisms must be strictly conditionally excluded from production builds. Even if hidden in UI, business logic endpoints can still be invoked.
**Prevention:** Always use `BuildConfig.DEBUG` checks at both the UI layer (to hide buttons) and the business logic layer (to prevent execution) for any mock or development-only features.
