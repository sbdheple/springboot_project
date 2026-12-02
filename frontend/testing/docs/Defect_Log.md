# Defect Log

## Lifecycle
New → Triaged → In Progress → Ready for Retest → Closed. Reopened defects return to Triaged with regression evidence.

## Current Log

| ID | Severity | Area | Status | Summary |
|---|---|---|---|---|
| DEF-001 | Minor | Visual | Closed | Legacy starter favicon removed from the app shell. |
| DEF-002 | Major | Data access | Closed | Employee-facing tables were protected with authenticated RLS policies. |
| DEF-003 | Minor | QA | Open | Browser end-to-end tests require configured credentials for the seeded local API account. |

## DEF-003 Reproduction
1. Start the backend and frontend with the local demo database.
2. Run the Playwright suite.
3. Submit the placeholder credentials in the login flow.
4. Observe the wall assertion fail when the account does not exist.

**Expected:** Test credentials are available in an isolated QA environment.

**Workaround:** Set `BRAGBOARD_TEST_EMAIL` and `BRAGBOARD_TEST_PASSWORD` to the demo credentials in the root README.

**Next action:** Configure environment-specific Playwright credentials without checking them into source control.
