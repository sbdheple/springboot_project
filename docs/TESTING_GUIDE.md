# BragBoard Software Testing Practical Guide

This guide covers the two confirmed exam modules: **Authentication / Registration & Login** and **Recognition Wall / Shout-outs**. The app already has a working React frontend and Spring Boot backend. This testing layer does not add product features or alter application behavior.

## 1. Overview and test pyramid

The test pyramid used here moves from fast, focused checks to broader checks:

1. **Unit tests (JUnit 5):** call pure shout-out policy methods and Bean Validation constraints directly, without mocks, a database, browser, or network.
2. **API/controller checks:** use the running backend and Swagger UI for end-to-end HTTP checks; JUnit does not mock controllers or service dependencies.
3. **UI automation (Selenium and Playwright):** exercise the real browser interface and running API for registration/login and shout-out creation.
4. **Manual testing:** follow the test cases in `docs/testing/manual-test-cases.csv`; record the actual result, pass/fail, and screenshot yourself.

The lower levels are quicker and easier to debug. Browser tests give confidence that the frontend, API, and database work together, but are slower and need the app running.

### Folder map

```text
backend/src/test/java/com/bragboard/
├── service/
│   └── ShoutoutPolicyTest.java
└── validation/
    └── RequestValidationTest.java

automation/
├── selenium/
│   ├── pom.xml
│   └── src/test/java/com/bragboard/automation/
│       ├── BragBoardUiTest.java
│       └── pages/
│           ├── AuthPage.java
│           └── WallPage.java
├── playwright/
│   ├── package.json
│   ├── playwright.config.ts
│   ├── pages/
│   │   ├── auth.page.ts
│   │   └── recognition-wall.page.ts
│   └── tests/auth-and-shoutouts.spec.ts
└── screenshots/
    ├── selenium/
    └── playwright/

docs/
├── TESTING_GUIDE.html
├── TESTING_GUIDE.md
└── testing/
    ├── manual-test-cases.csv
    ├── bug-report-template.csv
    ├── bug-report-template.md
    └── traceability.md
```

The repository also retains the original frontend suite in `frontend/tests/`. The focused exam JUnit tests call real validation and policy code directly. Selenium and Playwright are separate projects under `automation/`.

## Confirmed modules

| Module | Main code | UI | API |
|---|---|---|---|
| Authentication / Registration & Login | `AuthController`, `AuthService`, `AuthSession`, `Profile`, `SignUpRequest`, `LoginRequest`, `AuthResponse`, `AuthSessionRepository`, `ProfileRepository` | Auth screen in `frontend/src/App.tsx`: sign-in/sign-up forms, name, department, email, password, inline error, sign out | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Recognition Wall / Shout-outs | `WorkspaceController`, `ShoutoutController`, `WorkspaceService`, `ShoutoutService`, `ShoutoutPolicy`, `Shoutout`, `ShoutoutRequest`, `ShoutoutResponse`, `WorkspaceResponse`, `ShoutoutRepository` | Feed, search, department filter, composer, recipient tags in `frontend/src/App.tsx` | `GET /api/workspace`, `GET /api/shoutouts`, `GET /api/shoutouts/{id}`, `POST /api/shoutouts`, `PUT /api/shoutouts/{id}`, `DELETE /api/shoutouts/{id}` |

Shout-out comment and reaction routes share `ShoutoutController`, but are outside the selected test scope.

## 2. Prerequisites

- JDK 17 or newer. `backend/pom.xml` compiles the backend for Java 17.
- Node.js 18 or newer and npm.
- Google Chrome or Chromium for Selenium and Playwright browser tests.
- Internet access is needed on first install to retrieve Maven/npm packages and the Selenium driver. No paid service, Docker, API key, or external database is used.

Check the installed tools:

```text
java -version
node -v
npm -v
```

To confirm Java uses a 17+ version, look for `17`, `21`, or another later major version in the output.

## 3. Run the application and tests

### Start backend and frontend

Run each app in its own terminal. Start the backend first.

**macOS/Linux**

```sh
cd backend
./mvnw spring-boot:run
```

In another terminal:

```sh
cd frontend
npm install
npm run dev
```

**Windows Command Prompt**

```bat
cd backend
mvnw.cmd spring-boot:run
```

In another terminal:

```bat
cd frontend
npm install
npm run dev
```

Open the Vite URL printed in the terminal, usually `http://localhost:5173`. The API listens at `http://localhost:8080`. Seeded demo account: `maya.chen@bragboard.co` / `BragBoard123!`.

### Run all JUnit tests

**macOS/Linux**

```sh
cd backend
./mvnw clean test
```

**Windows**

```bat
cd backend
mvnw.cmd clean test
```

`clean` removes previous compiled test results, so the report describes a fresh run.

### Run one JUnit class or method

```sh
cd backend
./mvnw -Dtest=RequestValidationTest test
./mvnw test -Dtest=ShoutoutPolicyTest#validateMessage_minimumLengthMessage_returnsTrimmedMessage
```

Windows:

```bat
cd backend
mvnw.cmd -Dtest=RequestValidationTest test
mvnw.cmd test -Dtest=ShoutoutPolicyTest#validateMessage_minimumLengthMessage_returnsTrimmedMessage
```

Use the test class name without package and the exact Java method name after `#`.

### Generate and open JaCoCo

`./mvnw clean test` runs JaCoCo's prepare-agent and report goals. Open:

```text
backend/target/site/jacoco/index.html
```

From `backend/`:

```sh
# macOS
open target/site/jacoco/index.html

# Linux desktop
xdg-open target/site/jacoco/index.html
```

Windows:

```bat
start target\site\jacoco\index.html
```

The report currently excludes only the application entry point, configuration, DTOs, and JPA entities. Business services and controllers remain measured.

The latest no-mock JUnit run reports **5.32% line coverage** (15/282), **20.51% branch coverage** (16/78), **4.91% instruction coverage** (78/1590), and **3.19% method coverage** (3/94). `ShoutoutPolicy` is **100% line and branch covered** (15/15 lines, 16/16 branch outcomes). `AuthService`, `AuthController`, `ShoutoutService`, and `ShoutoutController` are at 0% in this isolated unit run because the tests intentionally do not construct persistence-backed services or mock their dependencies. Request DTOs are excluded from JaCoCo, so direct Bean Validation tests do not count toward the report. The low overall percentage reflects the deliberately narrow pure-logic test scope, not a claim that the rest of the application was tested by JUnit.

### Run Selenium

The backend and frontend must already be running. Selenium starts Chrome and uses WebDriverManager to resolve a compatible driver.

**macOS/Linux**

```sh
cd automation/selenium
../../backend/mvnw test
```

**Windows Command Prompt**

```bat
cd automation\selenium
..\..\backend\mvnw.cmd test
```

To show the browser instead of using headless mode:

```sh
../../backend/mvnw test -Dselenium.headless=false
```

Screenshots are saved to `automation/screenshots/selenium/` after each test, including failed tests. The default frontend URL is `http://localhost:5173`; override it with `BRAGBOARD_FRONTEND_URL` if needed.

If Chrome is not installed system-wide but you have installed Chromium with Playwright, point Selenium at that browser binary:

```sh
../../backend/mvnw test -Dselenium.browser.binary=/absolute/path/to/chrome
```

WebDriverManager still resolves the matching driver; the path is only for the browser executable.

### Run Playwright

Install dependencies and the Chromium browser once:

```sh
cd automation/playwright
npm install
npx playwright install chromium
```

Run the suite headless (the default):

```sh
npx playwright test
```

Run headed, one test, or interactive debug UI:

```sh
npx playwright test --headed
npx playwright test --grep "registration_validDetails"
npx playwright test --ui
```

View the HTML report after a run:

```sh
npx playwright show-report
```

Screenshots are captured after every test under `automation/screenshots/playwright/`. The HTML report is in `automation/playwright/playwright-report/`. Set `BRAGBOARD_FRONTEND_URL` to use a different frontend origin. For login-requiring checks, optional `BRAGBOARD_TEST_EMAIL` and `BRAGBOARD_TEST_PASSWORD` environment variables override the seeded demo account.

### One-command JUnit/coverage run

From the repository root:

```sh
# macOS/Linux
./test-all.sh

# Windows Command Prompt
test-all.bat
```

The script runs the backend JUnit suite with JaCoCo and prints the report location. It does not start the app or run browser suites.

## 4. Add a new test

### Add a direct business-logic test (no mocks)

Put a test beside the relevant pure logic tests under `backend/src/test/java/com/bragboard/`. Call the real pure method using simple values; do not use Mockito, mocks, or repository-backed methods.

```java
class ExamplePolicyTest {
    private final ExamplePolicy policy = new ExamplePolicy();

    @Test
    // Verifies valid input is normalized and accepted.
    void methodName_validInput_returnsExpectedResult() {
        assertEquals("normalized", policy.methodName("  normalized  "));
    }

    @Test
    // Verifies invalid input produces the expected status.
    void methodName_invalidInput_throwsBadRequest() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> policy.methodName("invalid"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
```

For DTO input constraints, build a real Jakarta `Validator` with `Validation.buildDefaultValidatorFactory()` and assert the resulting violations. Use positive, negative, and boundary values. The selected authentication service delegates to persistence/password/session collaborators, so these unit tests cover its pure request validation—not database-backed authentication behavior.

### Check an endpoint without mocks

Start the backend and use Swagger UI (`http://localhost:8080/swagger-ui.html`) or curl to check a real endpoint. Obtain a bearer token from login before protected operations. Submit valid and invalid signup/shout-out requests and inspect the real HTTP status and JSON field errors. The isolated JUnit unit suite does not use MockMvc or test doubles.

### Add a Selenium test and Page Object

Keep selectors and interactions in page objects under `automation/selenium/src/test/java/com/bragboard/automation/pages/`; keep scenario assertions in `BragBoardUiTest`.

```java
public class ExamplePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public ExamplePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void submit(String value) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='example-input']"))).sendKeys(value);
        driver.findElement(By.cssSelector("[data-testid='example-submit']")).click();
    }
}
```

```java
@Test
void example_validInput_showsConfirmation() {
    ExamplePage example = new ExamplePage(driver);
    example.submit("value");
    assertTrue(new WebDriverWait(driver, Duration.ofSeconds(10))
            .until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("[data-testid='example-result']"))).isDisplayed());
}
```

Use explicit waits, stable `data-testid` selectors, and unique test data. Never use `Thread.sleep`. The suite's `@AfterEach` saves a screenshot and closes its browser.

### Add a Playwright test and Page Object

Create a focused page object under `automation/playwright/pages/`, then test the user-visible result from `automation/playwright/tests/`.

```ts
export class ExamplePage {
  constructor(private readonly page: Page) {}

  async submit(value: string) {
    await this.page.getByTestId('example-input').fill(value);
    await this.page.getByTestId('example-submit').click();
  }
}
```

```ts
test('example_validInput_showsConfirmation', async ({ page }) => {
  const example = new ExamplePage(page);
  await page.goto('/');
  await example.submit('value');
  await expect(page.getByTestId('example-result')).toBeVisible();
});
```

Let Playwright's auto-waiting and `expect` handle synchronization; avoid fixed timeouts. Screenshots are enabled globally in `playwright.config.ts`.

### Add a manual test case

Append a row to `docs/testing/manual-test-cases.csv` using the existing columns. Assign the next unused ID in that module sequence (for example, after `TC-AUTH-008`, use `TC-AUTH-009`; after `TC-SHOUT-008`, use `TC-SHOUT-009`). Choose Positive or Negative, provide reproducible steps and test data, and leave **Actual Result** and **Status** blank until you execute it. Add the matching test IDs to `docs/testing/traceability.md`.

## 5. Workflow when code changes

- **New pure service/policy method:** add direct positive, negative, and boundary tests without mocks.
- **New endpoint:** check success and validation/error status against the running backend. Open `/swagger-ui.html` and verify the endpoint's method, path, request shape, and response.
- **New UI element:** add a stable `data-testid` in the component and update/use the appropriate Page Object.
- **Changed behavior:** update affected manual, unit, and browser tests; run the full backend suite, then relevant browser suites; verify coverage did not unexpectedly drop.
- **When scenarios change:** update manual test cases, screenshots/evidence as applicable, and finish by updating `docs/testing/traceability.md`.
- **Before reporting a bug:** rerun the steps, capture exact expected/actual behavior and environment, and separate app defects from test setup or stale data.

## 6. Troubleshooting

### Port already in use

The backend uses port 8080 and Vite typically uses 5173. Stop the process already bound to the port or configure another port, then keep Vite's API URL and backend CORS origin aligned. Check application startup logs for a `BindException`.

### H2 database lock

Only one backend process should use the same H2 file at once. Stop the previous backend instance normally before restarting. Do not remove database files while the app is running.

### Stale test data / reset local H2

The local H2 file is `backend/data/appdb.mv.db`; the demo seed runs when that database has no profiles. To reset **local demo data only**, stop the backend first, then remove the H2 data file:

```sh
# macOS/Linux, from the repository root (destructive to local app data)
rm -f backend/data/appdb.mv.db
```

```bat
:: Windows Command Prompt, from the repository root (destructive to local app data)
del backend\data\appdb.mv.db
```

Restart the backend to reseed. This discards local account/content changes; do not run against data you need to keep. If H2 still reports a lock, ensure no Java process is using the file before attempting a reset.

### Playwright browsers not installed

From `automation/playwright/`, run `npx playwright install chromium`. If Linux reports missing system libraries, follow the browser installation instructions printed by Playwright and install the OS packages available for that machine.

### Selenium driver/browser mismatch

WebDriverManager downloads a driver compatible with the detected Chrome version. Confirm Chrome is installed and reachable, then rerun the Selenium command. If the machine is offline, driver resolution cannot download anything; prepare the dependencies/driver while online. Do not add a manually managed driver binary to the repository.

### Tests pass locally but fail with stale data

UI tests use unique generated email addresses and shout-out content. The login and shout-out scenarios rely on the seeded Maya account and teammate profiles. If those demo rows were altered, stop the backend and reset only the disposable local H2 file as described above.

### Flaky UI tests

Check that both app processes are healthy, use explicit waits for visible/enabled state, use stable `data-testid` locators, and avoid fixed sleeps. Inspect the saved screenshot and Playwright HTML report/trace. Keep tests independent and use unique data instead of asserting an exact feed position or mutable count.

## 7. Exam-day checklist

### Before the exam

- Confirm Java 17+, Node/npm, Chrome/Chromium, Maven/npm dependencies, and Playwright browser installation.
- Start the backend and frontend; sign in using the seeded demo account.
- Run `./mvnw clean test` and verify all JUnit tests pass.
- Open the JaCoCo HTML report and understand the current percentage and uncovered behavior.
- Run Selenium and Playwright UI suites; verify screenshots and the Playwright HTML report are present.
- Complete the manual cases yourself and fill in actual result/status. Attach only evidence captured from actual execution.
- Review `docs/testing/traceability.md` and the blank bug report template.

### Bring

- Source code and this testing guide.
- Completed manual test cases and traceability map.
- JUnit test sources and Surefire results (`backend/target/surefire-reports/`).
- JaCoCo HTML report (`backend/target/site/jacoco/index.html`).
- Selenium and Playwright scripts, browser reports, and execution screenshots.
- Bug reports only for reproducible, genuinely observed defects.

### 10-minute pre-exam dry run

1. **Minute 0–1:** run `java -version`, `node -v`; confirm Chrome/Chromium is available.
2. **Minute 1–3:** start backend and frontend; wait for both ready messages.
3. **Minute 3–4:** sign in with the seeded account and verify the recognition wall loads.
4. **Minute 4–5:** run `cd backend && ./mvnw clean test`; confirm the test count and all-pass result.
5. **Minute 5–6:** open the JaCoCo index and locate overall line/branch coverage.
6. **Minute 6–8:** run Selenium and Playwright suites; check screenshots are created.
7. **Minute 8–9:** open the Playwright HTML report and confirm no stale failures.
8. **Minute 9–10:** open manual test cases and traceability; ensure your actual results/evidence are ready.

## 8. Viva questions and short answers

1. **What does `RequestValidationTest` verify?** It uses the real Bean Validation provider to check valid and invalid signup/login fields and shout-out request constraints.
2. **What does `ShoutoutPolicyTest` verify?** It calls the production policy directly to check message boundaries, normalization, recipient rules, and status exceptions.
3. **Why are there no authentication service unit tests?** `AuthService` depends on persistence, password hashing, and session records; this suite avoids test doubles and tests pure request constraints directly.
4. **How can I check an HTTP endpoint without mocks?** Start the real app and use Swagger UI or curl; sign in first to get a real bearer token for protected endpoints.
5. **Why use simple JUnit assertions?** They check actual return values, constraint violations, and expected status exceptions with little setup and no mocked behavior.
6. **What does a pure unit test avoid?** It uses no browser, network, Spring application context, database, or fake repository.
7. **What is a Page Object Model?** It keeps page locators and user interactions in a reusable page class; the scenario test focuses on the expected outcome.
8. **How do Selenium and Playwright differ here?** Both automate the real UI. Selenium uses WebDriver and explicit waits; Playwright has browser-context isolation, auto-waiting, and a built-in HTML reporter.
9. **What does the current JaCoCo line percentage mean?** Use the latest `backend/target/site/jacoco/index.html` report: line coverage is executed measured lines divided by all measured lines. It is not a pass rate.
10. **What does current branch coverage mean?** Use the latest JaCoCo report: branch coverage is executed conditional outcomes divided by measured branch outcomes; this suite directly exercises the shout-out policy alternatives.
11. **Why is overall coverage low when the two selected modules were tested?** JaCoCo includes the other non-excluded production services/controllers, including Insights, profile, comments, and reactions. They are outside this exam scope and therefore contribute uncovered code.
12. **Does 100% coverage mean bug-free?** No. It only means measured code executed. Weak assertions, missing requirements, untested data combinations, security gaps, and integration problems can still exist.
13. **What is positive versus negative testing?** Positive tests provide valid input and expect success; negative tests provide invalid, duplicate, unauthorized, or missing data and expect a controlled rejection.
14. **Verification versus validation?** Verification checks implementation artifacts against specifications (“building it right”); validation checks that the running app meets user needs (“building the right thing”).
15. **Which test design techniques appear in the manual cases?** Equivalence partitioning groups valid/invalid values (valid email vs malformed email); boundary value analysis checks password length 6 and shout-out length 10/1000; negative cases cover duplicate and unauthorized classes. Manual results must be recorded only after the actual run.

## Current testing baseline

At the time this guide was prepared, `cd backend && ./mvnw clean test` ran **15 JUnit tests: 15 passed, 0 failed, 0 skipped** using direct JUnit assertions and no Mockito. JaCoCo reported **5.32% line**, **20.51% branch**, **4.91% instruction**, and **3.19% method** coverage. Re-run the command after any code/test change; these figures reflect the deliberately pure unit test scope and will change when the test scope changes.

The browser suites contain three scenarios apiece: successful signup, invalid-password login, and shout-out creation after login. Their screenshots/reports are generated by running the suites; they are not a substitute for filling manual test results.
