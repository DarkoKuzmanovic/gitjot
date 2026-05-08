## 2026-02-14 - Fix Development Backdoor in Production
**Vulnerability:** A `mockLogin()` function acting as a development backdoor was exposed in the UI and business logic, meaning it could be triggered in production builds to bypass GitHub OAuth.
**Learning:** Development-only conveniences, like a mock login or test credentials, can easily slip into production if not conditionally restricted.
**Prevention:** Conditionally exclude all development backdoors and mock authentication mechanisms from production builds using `BuildConfig.DEBUG` checks at both the UI level (to hide the element) and the business logic level (to block the operation if called).
