## 2024-05-24 - [Remove Mock Login Backdoor from Production]
**Vulnerability:** A mock login "backdoor" button and function existed in the production build without protection, which could allow unauthorized user mocking and mock token injection.
**Learning:** Development tools and mock authentication methods must be strictly enclosed by environment checks (e.g., `BuildConfig.DEBUG` or designated mock token variables) to ensure they are excluded from the release APK/AAB during the build process.
**Prevention:** Always use `BuildConfig.DEBUG` and conditional UI rendering for all development features, mock data generation, or bypass mechanisms. Also, separate debug and release logic clearly in build configuration.
