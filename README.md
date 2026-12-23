# Shady Meadows B&B — Full-Stack Test Automation Framework

[![Automated Test Suite](https://github.com<YOUR-GITHUB-USERNAME>/<YOUR-REPO-NAME>/actions/workflows/ci-tests.yml/badge.svg)](https://github.com<YOUR-GITHUB-USERNAME>/<YOUR-REPO-NAME>/actions/workflows/ci-tests.yml)
[![Live Allure Report](https://img.shields.io/badge/Allure_Report-View_Latest_Run-brightgreen)](https://chrisoostveen.github.io/BedAndBreakfast/allure-maven.html)

A code-first, full-stack test automation framework built in **Java 25** validating the **Restful-Booker-Platform** (Shady Meadows B&B) across its REST microservices and React/Next.js web interfaces.

> **Architectural Blueprint:** See [TEST_STRATEGY.md](TEST_STRATEGY.md) for the risk-based test pyramid, layer responsibilities, data isolation strategy, and quality gates.

---

## Tech Stack & Design Decisions

| Concern | Technology | Rationale |
| :--- | :--- | :--- |
| **Language & Build** | Java 25 (Temurin) + Maven | Strongly typed `record` DTOs mapped to OpenAPI schemas and clean Maven lifecycle integration. |
| **API Layer** | Spring `RestClient` + Jackson | Production-grade, type-safe HTTP client handling JSON serialization and `4xx` negative testing without heavy third-party DSLs. |
| **UI Layer** | Playwright for Java | Semantic, user-facing locators (`getByRole`, `getByPlaceholder`, `getByTestId`), isolated browser contexts, and failure traces. |
| **BDD & DI** | Cucumber + JUnit 5 + PicoContainer | Expressive Gherkin specifications with constructor-based dependency injection (`ScenarioContext`)—zero `static` state. |
| **Reporting & CI/CD** | Allure Report + GitHub Actions | Automated execution against containerized microservices on every push, publishing interactive HTML reports to GitHub Pages. |

---

## Project Architecture

```text
├── .github/workflows/ci-tests.yml     # CI/CD pipeline + GitHub Pages Allure deployment
├── src/test/
│   ├── java/nl/portfolio/qa/
│   │   ├── api/
│   │   │   ├── clients/               # Spring RestClient service wrappers (Auth, Room, Booking)
│   │   │   └── models/                # OpenAPI Java record DTOs
│   │   ├── config/                    # Externalized configuration with CLI override support
│   │   ├── context/                   # PicoContainer scenario state & cleanup registry
│   │   ├── hooks/                     # Dynamic @After API teardown & Allure failure attachments
│   │   ├── runners/                   # JUnit 5 Cucumber Platform Suite runner
│   │   ├── steps/                     # Thin step definitions separated by @api, @ui, @hybrid
│   │   └── ui/
│   │       ├── pages/                 # Playwright Page Object Models
│   │       └── PlaywrightManager.java # On-demand browser lifecycle & trace capture
│   └── resources/
│       ├── features/                  # Gherkin specifications (@api, @ui, @hybrid)
│       └── config.properties          # Environment & browser defaults
├── docker-compose.yml                 # Local & CI microservices stack
├── pom.xml
└── TEST_STRATEGY.md
```

---

## Running Locally

### 1. Start the Application Under Test
```bash
docker compose up -d
```
The web UI will be available at `http://localhost:8080` (Admin portal at `http://localhost:8080/admin`).

### 2. Execute Tests via Maven
```bash
# Run the full suite (@api, @ui, @hybrid)
mvn test

# Run only fast smoke checks
mvn test -Dcucumber.filter.tags="@smoke"

# Run only API or UI layers
mvn test -Dcucumber.filter.tags="@api"
mvn test -Dcucumber.filter.tags="@ui"

# Run in headed browser mode for local debugging
mvn test -Dbrowser.headless=false
```

### 3. Generate & View Allure Report Locally
```bash
mvn allure:serve
```
