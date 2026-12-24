# Test Automation Strategy — Shady Meadows B&B (Restful-Booker-Platform)

## 1. Purpose & Objectives
This document defines the risk-based test automation strategy for the **Restful-Booker-Platform** (Shady Meadows B&B). The objective is to validate core business workflows across both the REST API microservices and the React web front-end while ensuring fast feedback, maintainability, and deterministic execution in CI/CD.

---

## 2. System Under Test (SUT) Overview
The application is a full-stack hotel booking system composed of:
* Guest Front-End (`/`): Public web interface for viewing rooms, checking availability, making reservations, and submitting contact messages.
* Admin Front-End (`/admin`): Authenticated back-office portal for room management, booking administration, and message handling.
* Backend Microservices (`/api/*`): Spring Boot REST services (`auth`, `booking`, `room`, `message`, `branding`) documented via OpenAPI/Swagger definitions and backed by a shared data store.

### Key SUT Characteristics & Constraints
* **Shared State:** Mutations via `/api/booking` or `/api/room` are immediately reflected in both the Guest and Admin UIs.
* **Public Sandbox Reset:** The hosted demo environment (`https://automationintesting.online`) resets its database and invalidates authentication tokens every 10 minutes. All automated tests must therefore generate their own prerequisites dynamically and never rely on pre-existing database IDs.

---

## 3. Technology Stack & Architectural Rationale
Every tool in this framework is chosen to prioritize type safety, maintainability, and seamless integration into modern Java/Spring ecosystems:

| Layer / Concern | Chosen Tool | Architectural Rationale |
| :--- | :--- | :--- |
| **Language & Build** | Java 21 + Maven | Strong typing, modern `record` DTOs for OpenAPI payloads, and standard enterprise build lifecycle. |
| **BDD & Test Runner** | Cucumber + JUnit 5 | Expresses business behavior in readable Gherkin while supporting tag-based suite execution (`@smoke`, `@regression`). |
| **API Client** | Spring `RestClient` | Native Spring HTTP client providing strongly typed request/response deserialization against OpenAPI DTOs without third-party DSL lock-in. |
| **UI Automation** | Playwright for Java | Reliable auto-waiting, isolated browser contexts per scenario, and built-in trace/screenshot capture to eliminate UI flakiness. |
| **Reporting** | Allure Report | Unified reporting across API and UI layers, attaching HTTP logs and Playwright failure artifacts for rapid triage. |

---

## 4. Test Pyramid & Layer Responsibilities
To avoid slow, brittle end-to-end suites, test coverage is distributed intentionally across three layers:

### 4.1 API Layer (`@api` — Cucumber + Spring `RestClient`)
* **Scope:** Business rules, data validation, authentication/authorization boundaries, and HTTP contract compliance.
* **Target Scenarios:**
  * **Auth Service:** Valid token issuance (`200`), invalid credential rejection (`401`/`403`), and protected endpoint access without tokens.
  * **Booking Service:** Creating valid reservations (`201`), preventing double-bookings on overlapping dates (`409 Conflict`), and rejecting missing/malformed payloads (`400 Bad Request`).
  * **Room & Message Services:** Full CRUD lifecycle and DTO schema verification.
* **Excluded:** Browser rendering, CSS layout, and client-side routing.

### 4.2 UI Layer (`@ui` — Cucumber + Playwright)
* **Scope:** Critical user journeys, interactive browser components (date-picker calendar), and client-side form feedback.
* **Target Scenarios:**
  * **Guest Booking Journey:** Selecting available dates on the UI calendar, entering guest details, and verifying booking confirmation.
  * **Guest Inquiry:** Submitting the contact form and verifying UI confirmation feedback.
  * **Admin Portal:** Logging in via `/admin` and verifying room/booking visibility.
* **Excluded:** Exhaustive boundary permutations and negative input combinations (covered rapidly at the API layer).

### 4.3 Hybrid Layer (`@hybrid` — `RestClient` + Playwright)
* **Scope:** Cross-layer state synchronization and fast test-data orchestration.
* **Target Patterns:**
  * **API Precondition → UI Verification:** Create a room or booking via `RestClient` (`Given`), then verify its immediate visibility in the Admin or Guest UI via Playwright (`Then`).
  * **UI Action → API Verification & Cleanup:** Submit a booking via Playwright (`When`), verify the persisted DTO via `RestClient` (`Then`), and delete the test record (`After`).

---

## 5. Test Data Management & Isolation Strategy
To guarantee repeatability across local runs, shared sandboxes, and parallel CI workers:
1. **Dynamic Data Generation:** Unique guest names, emails, and non-overlapping future date windows are generated per scenario at runtime.
2. **Scoped Auth Tokens:** Authentication tokens are acquired dynamically per scenario context rather than cached globally across runs (mitigating the 10-minute sandbox reset).
3. **Deterministic Teardown (`@After`):** Any room, booking, or message created during a test is explicitly deleted via `RestClient` in Cucumber teardown hooks, regardless of test outcome.

---

## 6. Execution Strategy & Quality Gates
Tests are categorized using Cucumber tags to support tiered feedback loops:
* `@smoke`: Critical happy-path scenarios across API and UI (target runtime: `< 45 seconds`). Executed on every push and pull request.
* `@regression`: Full functional coverage including negative API validations, boundary dates, and hybrid flows. Executed on pull requests to `main` and nightly schedules.

### Environment Configuration
The target environment is externalized via `config.properties` and overridable via Maven CLI (`-Dbase.url=...`), allowing seamless switching between the public sandbox (`https://automationintesting.online`) and a local/CI Docker instance (`http://localhost:8080`).

### Concurrency, Thread Safety & Execution Strategy

* **Intentional Sequential Execution:** With a focused 10-scenario suite executing in seconds, tests run sequentially by default. Enabling parallel workers at this scale adds configuration complexity without meaningful CI time savings, and avoids artificial race conditions on shared storefront views (such as asserting room categories on the public landing page).
* **Parallel-Ready Architecture:** Every scenario receives isolated instances of `ScenarioContext`, `PlaywrightManager` (`BrowserContext`), and Spring `RestClient` wrappers via Cucumber PicoContainer constructor injection—with zero `static` mutable state. If the suite scales to 100+ scenarios, parallel execution can be enabled via `junit-platform.properties` (`cucumber.execution.parallel.enabled=true`) with minimal refactoring.

---

## 7. Failure Diagnostics & Observability
When a scenario fails in CI/CD, engineers should not need to reproduce it locally to diagnose the root cause:
* **UI Failures:** Playwright automatically captures a full-page screenshot and trace archive on failure, attached directly to the Allure report.
* **API Failures:** `RestClient` request/response details (method, URI, status code, and payload bodies) are logged to the scenario context and attached to the report upon assertion failure.
