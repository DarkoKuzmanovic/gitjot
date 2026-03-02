## 2024-05-24 - [CRITICAL] Prevent Mock Login in Production
**Vulnerability:** A mock login feature used for development bypassing actual GitHub OAuth was completely exposed and accessible in production builds. Any user could trigger an authenticated state without verifying their identity.
**Learning:** Development tools and backdoors left in the application can become critical vulnerabilities when shipped. They must be explicitly excluded from production builds.
**Prevention:** In Android codebases, ensure development features and UI buttons are conditionally exposed using `BuildConfig.DEBUG` checks to guarantee they are entirely absent in production.
