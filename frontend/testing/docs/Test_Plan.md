# BragBoard Test Plan

## Objective
Validate authentication, recognition posting, tagging, collaboration, role boundaries, reporting, and responsive user experience.

## Scope
- Authentication: valid login, invalid login, sign-up, and expired session handling.
- Recognition wall: chronological feed, department/search filters, multi-select recipients.
- Collaboration: like, clap, star, comments, nested replies.
- Access control: employee versus admin permissions and protected data access.
- Quality signals: statement, branch, function, and line coverage with an 80% minimum target.

## Test Layers
1. **Unit/API automation** in Vitest validates security helpers, input rules, reaction aggregation, and authorization decisions.
2. **UI automation** in Playwright covers login, post creation entry, tagging entry, and interaction entry points.
3. **Manual exploratory QA** validates visual hierarchy, keyboard navigation, empty states, network failures, and mobile layouts.
4. **Performance sampling** uses the included JMeter-style report format for baseline comparison.

## Environment
- Node.js 18+
- Vite development server
- Spring Boot API on `http://localhost:8080` with its seeded H2 database
- Chromium for Playwright
- Chromium DevTools throttling for exploratory mobile checks

## Bug Categories
- Critical: authentication bypass, data loss, or complete outage.
- Major: primary user flow blocked, incorrect permissions, or persistent data corruption.
- Minor: cosmetic defect, copy issue, or low-impact edge case.

## Entry / Exit Criteria
Testing begins when the app builds and database access is available. Release testing exits when all critical/major cases pass, no open security defect remains, and coverage meets the agreed target or exceptions are documented.

## Commands
- `npm test` runs unit/API automation.
- `npm run test:coverage` generates coverage output.
- `npm run test:e2e` runs Playwright browser checks.
