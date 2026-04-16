## 2026-02-14 - Prevent Development Backdoors from Leaking to Production
**Vulnerability:** A mock login backdoor and hardcoded development token were present in the production codebase, exposing a way to bypass GitHub device flow authentication.
**Learning:** Development aids like mock logins or tokens must be strictly confined to development builds and completely compiled out of release artifacts to prevent exploitation.
**Prevention:** Use `BuildConfig.DEBUG` checks in UI to hide backdoor access, implement equivalent guards in the business logic (ViewModels) to block calls, and inject sensitive mock credentials via `buildConfigField` specific to debug builds.
