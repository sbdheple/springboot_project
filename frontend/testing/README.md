# BragBoard QA Suite

This folder contains the QA documentation and performance baseline. Automated frontend tests live under `tests/`; the in-app QA tab summarizes the suite for project stakeholders. BragBoard data is served by the Spring Boot API in `../backend`.

Run `npm test` for the fast suite, `npm run test:coverage` for coverage output, and `npm run test:e2e` for Playwright browser automation. From the repository root, run Java service tests with `cd backend && ./mvnw clean test`.
