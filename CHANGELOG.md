# Changelog

## Unreleased — November 2026

- Smoke and regression tags, with data-driven MacBook and iPhone search examples.
- Assert actual product names, empty-search text and successful-login breadcrumb visibility.
- Replace potentially valid random negative-search terms with a deterministic nonexistent product term.
- Manual CI inputs for Chrome/Firefox and Cucumber tag expressions; automatic checks use the smoke suite.
- Configurable application URL and page-load timeout; use the HTTPS demo endpoint by default.
- Propagate test failures to CI while preserving Allure reports; publish Pages only from master outside pull requests.
- Correct local execution commands and remove the unused preview compiler flag.
- Keep current Allure results inside the cleanable Maven target directory to avoid mixing tracked historical results into the new report.
- Add three isolated Selenium search scenarios against an owned local HTTP fixture; automatic CI uses @local while external demo suites remain explicit and unverified.
- Validate Chrome and Firefox, cache Allure, retain per-browser reports, assert rejected registrations and clear stale driver references even if quit fails.
