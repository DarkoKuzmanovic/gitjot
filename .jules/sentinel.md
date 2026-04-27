## 2026-02-14 - Exposing Dev Backdoors in Production
**Vulnerability:** A mock authentication backdoor (`mockLogin()`) was exposed in the production application, allowing users to bypass real GitHub OAuth device flow and authenticate as a fake user, potentially leading to unauthorized access and corrupted app state.
**Learning:** Development tools and mock authentications must explicitly verify build environment types (`BuildConfig.DEBUG`) at both the UI and the logic layers. Even if the UI element is hidden, the ViewModel or API layer could still be invoked maliciously.
**Prevention:** Always wrap development-only UI components and backend logic with `if (BuildConfig.DEBUG)` checks.
