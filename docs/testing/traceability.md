# Test traceability

Selected modules: **Authentication / Registration & Login** and **Recognition Wall / Shout-outs**.

The JUnit suite intentionally tests only pure validation and policy behavior directly; it does not mock repository-backed services or controllers. Browser tests exercise real UI/API flows. “Not covered” means no automated test currently verifies that scenario.

| Test case | Requirement / scenario | JUnit test (direct logic only) | Selenium test | Playwright test |
|---|---|---|---|---|
| TC-AUTH-001 | Valid account login | `RequestValidationTest.login_validEmailAndPassword_haveNoViolations` checks input constraints only | `BragBoardUiTest.shoutout_validMessageAndRecipient_appearsOnRecognitionWall` (login prerequisite) | `shoutout_validMessageAndRecipient_appearsOnRecognitionWall` (login prerequisite) |
| TC-AUTH-002 | Register a new account | `RequestValidationTest.signup_validFieldsAndMinimumPassword_haveNoViolations` checks request constraints only | `BragBoardUiTest.registration_validDetails_opensRecognitionWall` | `registration_validDetails_opensRecognitionWall` |
| TC-AUTH-003 | Sign out and invalidate session | Not covered | Not covered | Not covered |
| TC-AUTH-004 | Duplicate registration rejected | Not covered by direct pure-logic unit tests | Not covered | Not covered |
| TC-AUTH-005 | Invalid email validation | `RequestValidationTest.signup_malformedEmail_reportsEmailViolation` | Not covered | Not covered |
| TC-AUTH-006 | Incorrect password rejected | JUnit validates request format only; password authentication is checked in browser automation | `BragBoardUiTest.login_incorrectPassword_displaysAuthenticationError` | `login_incorrectPassword_displaysAuthenticationError` |
| TC-AUTH-007 | Protected profiles route requires authentication | Not covered | Not covered | Not covered |
| TC-SHOUT-001 | Create shout-out with valid recipient | `ShoutoutPolicyTest.validateRecipients_distinctRecipients_succeeds` checks recipient policy; `RequestValidationTest.shoutout_missingRequiredInput_reportsViolations` covers request constraints | `BragBoardUiTest.shoutout_validMessageAndRecipient_appearsOnRecognitionWall` | `shoutout_validMessageAndRecipient_appearsOnRecognitionWall` |
| TC-SHOUT-002 | 1000-character message boundary | `ShoutoutPolicyTest.validateMessage_maximumLengthMessage_returnsMessage` | Not covered | Not covered |
| TC-SHOUT-003 | Filter the wall by department | Not covered | Not covered | Not covered |
| TC-SHOUT-004 | Reject message below minimum / invalid length | `ShoutoutPolicyTest.validateMessage_nullOrOutOfRange_throwsBadRequest`; request DTO minimum is also exercised by `RequestValidationTest.shoutout_missingRequiredInput_reportsViolations` | Not covered | Not covered |
| TC-SHOUT-005 | Require at least one recipient | `RequestValidationTest.shoutout_missingRequiredInput_reportsViolations` | Not covered | Not covered |
| TC-SHOUT-006 | Reject a missing recipient | `ShoutoutPolicyTest.validateRecipients_emptyOrMissingRecipient_throwsNotFound` | Not covered | Not covered |
| TC-SHOUT-007 | Reject duplicate recipient IDs | `ShoutoutPolicyTest.validateRecipients_duplicateProfileIds_throwsBadRequest` | Not covered | Not covered |
| TC-SHOUT-008 | Workspace route requires authentication | Not covered | Not covered | Not covered |

## JUnit inventory

There are **15 direct JUnit 5 test methods** with ordinary assertions and no Mockito:

- `RequestValidationTest` (7): signup valid fields, blank required fields, malformed email, password bounds, login valid fields, login invalid fields, and shout-out request required inputs. These tests invoke the actual Bean Validation provider.
- `ShoutoutPolicyTest` (8): minimum message length and trimming, maximum message length, null/out-of-range messages, valid recipient sets, self-tagging, empty/missing recipients, and duplicate profile IDs. These call the production policy object directly.

The tests do not claim to verify database persistence, session creation, controller routing, or the full signup/shout-out workflow. Those are exercised through the existing Selenium and Playwright browser suites where specified above.
