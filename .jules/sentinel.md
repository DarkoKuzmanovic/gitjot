## 2025-02-15 - Development backdoor exposed in production

**Vulnerability:** A `mockLogin()` function that sets a hardcoded mock token and creates a fake user session was available in all build environments, including production builds. This allowed potential attackers to bypass GitHub OAuth authentication completely if they could trigger the function.

**Learning:** Development-only conveniences and backdoors (like mock authentication) must be strictly isolated to debug builds. They often sneak into production if not explicitly guarded, providing simple authentication bypass mechanisms.

**Prevention:** Always wrap development backdoors or mock features with environment checks, such as `if (BuildConfig.DEBUG)` in Android or similar checks in other frameworks. Ensure these checks happen at the business logic level (e.g., ViewModel) as well as the UI level (e.g., removing the button from the screen) to prevent API or programmatic abuse.
