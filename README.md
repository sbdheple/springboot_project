# BragBoard

BragBoard is a React/Vite recognition wall with a Spring Boot REST API and persistent database. The original screens and styling remain in `frontend/`; user profiles, shout-outs, recipients, reactions, comments, and sessions are stored by the backend.

For detailed setup, code structure, API flow, testing, and troubleshooting, see the [developer guide](developers/guide.html).

## Requirements

- Java 17+
- Node.js 18+ and npm
- MySQL only if using the optional MySQL profile

## Run locally

1. Start the backend:x

   ```sh
   cd backend
   ./mvnw spring-boot:run
   ```

2. In another terminal, start the frontend:

   ```sh
   cd frontend
   npm install
   npm run dev
   ```

3. Open the Vite URL printed in the frontend terminal (normally `http://localhost:5173`).

The default H2 database is created under `backend/data/appdb`; no database installation is required. The H2 console is at `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/appdb`, username `sa`, blank password).

Demo sign-in:

- Employee: `maya.chen@bragboard.co`
- Admin: `taylor.morgan@bragboard.co`
- Password for either: `BragBoard123!`

New users can also create an account from the signup form; signup starts an authenticated session immediately.

## Run both apps

- macOS/Linux: `./run.sh`
- Windows: double-click `run.bat` or run it from Command Prompt.

## Tests and coverage

Run backend JUnit tests and JaCoCo coverage:

```sh
cd backend
./mvnw clean test
```

Open `backend/target/site/jacoco/index.html` for the coverage report.

The frontend retains its existing test commands:

```sh
cd frontend
npm test
npm run test:coverage
npm run test:e2e
```

For authenticated Playwright checks, set `BRAGBOARD_TEST_EMAIL` and `BRAGBOARD_TEST_PASSWORD` to the demo credentials above.

## Optional MySQL

Create a MySQL database and apply `backend/src/main/resources/schema-mysql.sql`. Set `MYSQL_URL`, `MYSQL_USER`, and `MYSQL_PASSWORD` as needed, then start with the `mysql` profile:

```sh
cd backend
./mvnw spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=mysql
```

The MySQL profile uses Hibernate schema updates for development; the SQL file provides the corresponding initial schema.

## API overview

API docs: `http://localhost:8080/swagger-ui.html`. All `/api/**` endpoints other than registration and login require the bearer token returned by `/api/auth/login` or `/api/auth/register`.

| Module | Endpoints |
|---|---|
| Authentication | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Profiles | `GET /api/profiles`, `PUT /api/profiles/me` |
| Workspace and recognition wall | `GET /api/workspace?department=&search=`, `GET /api/shoutouts?department=&search=`, `GET /api/shoutouts/{id}` |
| Shout-outs and tagging | `POST /api/shoutouts`, `PUT /api/shoutouts/{id}`, `DELETE /api/shoutouts/{id}` |
| Reactions | `POST /api/shoutouts/{id}/reactions`, `DELETE /api/shoutouts/{id}/reactions/{type}` |
| Comments and replies | `POST /api/shoutouts/{id}/comments`, `PUT /api/comments/{id}`, `DELETE /api/comments/{id}` |
| Insights and export | `GET /api/analytics`, `GET /api/analytics/export` |

The in-app QA center retains its existing local test-case and defect-log downloads; the Insights report is generated from persisted database records.

## Testing

The detailed [HTML testing guide](docs/TESTING_GUIDE.html) (Markdown source: [docs/TESTING_GUIDE.md](docs/TESTING_GUIDE.md)) covers direct JUnit business-logic tests, Selenium and Playwright projects, manual test cases, and the traceability matrix. The backend unit tests use no Mockito. Run backend tests and JaCoCo from the root with `./test-all.sh` (Windows: `test-all.bat`). The report is written to `backend/target/site/jacoco/index.html`. UI suites and screenshot locations are documented in the testing guide.
