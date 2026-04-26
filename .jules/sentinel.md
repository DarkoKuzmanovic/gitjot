## 2025-02-14 - Fix Auth Bypass Backdoor
**Vulnerability:** A development-only authentication backdoor (`mockLogin()`) was present in both UI (`LoginScreen.kt`) and business logic (`LoginViewModel.kt`) without being conditionally removed from production builds. This allowed potential unauthorized access to the application in release builds.
**Learning:** Development aids such as mocked authentication functions, debug buttons, or backdoor bypasses must always be stripped from production code to prevent unauthorized authorization bypass in production applications.
**Prevention:** Use `BuildConfig.DEBUG` checks around both UI buttons/entry points AND the underlying business logic methods so they are compiled out or immediately return in release versions.
