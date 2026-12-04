# QA Automation Suite (Selenium + REST Assured + DB)

Java 17 · Maven · TestNG · Selenium 4 · REST Assured 5 · AssertJ · H2/JDBC · Allure · Docker/Selenium Grid

## Layout
```
src/test/java/com/qa/suite
├── config/     ConfigReader        config.properties + -D overrides
├── driver/     DriverFactory       ThreadLocal driver; local or Selenium Grid
├── listeners/  RetryAnalyzer, RetryListener
├── base/       BaseUiTest          setup/teardown, screenshot -> Allure + target/screenshots
├── pages/      BasePage, LoginPage, InventoryPage   (Page Object Model + Allure steps)
├── db/         DbUtil              JDBC helper; seeds in-memory H2 from schema.sql
└── tests/
    ├── ui/     LoginUiTest, CartUiTest                  -> SauceDemo
    ├── api/    PostsApiTest, SchemaApiTest, ApiVsDbTest -> JSONPlaceholder
    └── db/     UserDbTest                               -> H2
src/test/resources
├── config.properties, allure.properties, schema.sql
├── schemas/    post / posts-list / user JSON schemas
└── META-INF/services/org.testng.ITestNGListener   (registers RetryListener)
docker-compose.yml, Dockerfile, docker/wait-for-grid.sh
.github/workflows/ci.yml, Jenkinsfile
```

## Run locally
```
mvn test                                  # everything, 4 parallel threads, headless Chrome
mvn test -Dgroups=api                     # api | db | ui | api,db
mvn test -Dgroups=ui -Dheadless=false     # watch the browser
mvn test -Dbrowser=firefox
mvn test -DthreadCount=1                  # effectively serial (debugging)
mvn test -Dretry.count=0                  # disable retries
```

## Allure report
```
mvn test
mvn allure:serve        # builds and opens the report (downloads Allure CLI on first run)
mvn allure:report       # static report in target/site/allure-maven-plugin
```
UI failures carry a screenshot; API calls carry full request/response; page-object actions show as steps.

## Parallel execution
Configured in `pom.xml` (`parallel=methods`, `threadCount=4`). Each test thread gets its own
WebDriver (ThreadLocal), API specs are read-only after `@BeforeClass`, and DB tests use
isolated transactions. Rules to keep it safe: no static mutable test state; clean up what you create.

## Retries
`retry.count` (default 1) extra attempts for any failed test. Retried attempts show up in Allure.
Treat retries as a safety net, not a fix: track tests that only pass on retry and repair them.

## JSON schema validation
`SchemaApiTest` validates structure/types with `matchesJsonSchemaInClasspath(...)`. Schemas are draft-04
(the version REST Assured's validator supports).

## Docker + Selenium Grid
```
docker compose up -d selenium-hub chrome firefox      # grid UI: http://localhost:4444
mvn test -Dgroups=ui -Dgrid.url=http://localhost:4444 # run from host against the grid
docker compose down -v

# or run the tests themselves inside a container:
docker compose --profile run up --build --abort-on-container-exit tests
BROWSER=firefox MVN_ARGS="-Dgroups=ui" docker compose --profile run up --build --abort-on-container-exit tests
```

## CI
- **GitHub Actions** (`.github/workflows/ci.yml`): API+DB job -> UI matrix (Chrome, Firefox) -> Allure report artifact. Runs on push, PR, nightly, and manually.
- **Jenkins** (`Jenkinsfile`): starts the grid via compose, runs tests with parameters (browser, groups, threads), publishes JUnit + Allure, tears the grid down.
