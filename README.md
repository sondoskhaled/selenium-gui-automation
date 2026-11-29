# selenium-gui-automation

GUI test automation framework for [the-internet.herokuapp.com](https://the-internet.herokuapp.com/) built with
**Java 21, Selenium WebDriver 4, TestNG, Maven** and **Allure** reporting, with a GitHub Actions pipeline that
runs Chrome and Firefox headless every day.

> Part of the Senior Software QC Automation Assessment (repository 1 of 3).

---

## 1. Tech stack

| Area | Choice | Version |
|---|---|---|
| Language | Java (compiler `release`) | 21 |
| Build | Maven | 3.9+ |
| Browser automation | Selenium WebDriver (drivers resolved by Selenium Manager) | 4.54.0 |
| Test runner | TestNG | 7.12.0 |
| Reporting | Allure (allure-testng + allure-maven, Allure Report 2) | 2.35.6 / 3.2.0 / 2.46.2 |
| Test data | JSON via Jackson | 2.23.0 |
| Logging | SLF4J + Logback | 2.0.20 / 1.6.8 |
| CI | GitHub Actions (`ubuntu-latest`) | — |

## 2. Assessment scenarios

| Scenario | Test | Flow |
|---|---|---|
| A. File Upload | [`FileUploadTest`](src/test/java/com/seniorqc/gui/tests/FileUploadTest.java) | Home → File Upload → choose a small image → Upload → verify "File Uploaded!" and the exact file name. Data-driven: PNG and JPG. |
| B. Dynamic Loading | [`DynamicLoadingTest`](src/test/java/com/seniorqc/gui/tests/DynamicLoadingTest.java) | Home → Dynamic Loading → Example 2 → Start → wait for loading to finish → verify the text is exactly `Hello World!`. |

## 3. Browser support

| Browser | Local execution (macOS) | GitHub Actions (ubuntu-latest) |
|---|---|---|
| Chrome | Supported (default) | Supported |
| Firefox | Supported | Supported |

- The browser is selected only through configuration (`browser` property), never in test code.
- Any other value fails fast: `Unsupported browser 'xyz'. Supported values: chrome, firefox.`
- Selenium Manager is told never to download a browser (`SE_AVOID_BROWSER_DOWNLOAD=true` in Surefire),
  so a missing browser fails immediately instead of triggering a silent, large download. Drivers are still
  resolved automatically.

## 4. Architecture

```
Tests (scenario flow only)
  └─ Page Objects (fluent actions + verification methods with TestNG Assert, Allure @Step)
       └─ BasePage (explicit waits, click/text helpers, reusable verifyText / verifyUrlEndsWith)
            └─ DriverManager (ThreadLocal WebDriver lifecycle, timeouts)
                 └─ DriverFactory (BrowserType switch, browser options)
                      └─ Config (-D  >  environment variable  >  config.properties)
```

Key decisions:

- **Page Object Model with fluent API.** Every action returns the next page object, so a test reads as the scenario.
- **Assertions live in page objects.** Pages expose meaningful verification methods
  (`verifyUploadSucceeded`, `verifyFinishText`, `verifyPageOpened`) built on reusable `BasePage` helpers.
  Every failure message states what was compared, the locator and the page URL, e.g.
  `Dynamic loading result text mismatch (locator By.cssSelector: #finish h4, page …/dynamic_loading/2) expected [Hello World] but found [Hello World!]`.
  Tests contain no `Assert` calls — only the flow and the expected data.
- **Explicit synchronization only.** Implicit wait is 0; every interaction waits through `WebDriverWait`.
  Example 2's result element does not exist until loading completes, so it is located with a fresh
  `visibilityOfElementLocated` after `#loading` disappears. No `Thread.sleep`.
- **One `BrowserType` enum + one `DriverFactory` switch.** Adding a browser = one enum constant + one `case`.
- **Fresh browser per test**, always closed in `@AfterMethod(alwaysRun = true)`; `ThreadLocal` keeps it parallel-safe.
- **Failure evidence.** `FailureEvidenceListener` (an `IInvokedMethodListener`, registered with `@Listeners` on
  `BaseTest`) captures a screenshot and page source right after a failing test method — *before* `@AfterMethod`
  closes the browser — saves the PNG under `target/screenshots/<browser>/` and attaches both to Allure.
- **No automatic retries**, no unnecessary abstractions, no Maven profiles.

Test example:

```java
new HomePage(driver())
        .open()
        .openDynamicLoading()
        .verifyPageOpened()
        .openExample2()
        .verifyPageOpened()
        .clickStart()
        .waitForLoadingToFinish()
        .verifyFinishText(data.expectedText());
```

## 5. Project structure

```
selenium-gui-automation/
├── pom.xml
├── .github/workflows/gui-tests.yml
└── src/
    ├── main/java/com/seniorqc/gui/
    │   ├── config/   Config.java                       typed config, precedence -D > env > file
    │   ├── driver/   BrowserType.java                  chrome, firefox
    │   │             DriverFactory.java                browser options
    │   │             DriverManager.java                ThreadLocal lifecycle
    │   ├── pages/    BasePage.java, HomePage.java, FileUploadPage.java, UploadResultPage.java,
    │   │             DynamicLoadingPage.java, DynamicLoadingExample2Page.java
    │   └── utils/    TestDataReader.java               JSON rows + classpath file paths
    └── test/
        ├── java/com/seniorqc/gui/
        │   ├── base/       BaseTest.java               suite validation, browser per test
        │   ├── data/       TestDataProviders.java      @DataProvider methods
        │   ├── listeners/  FailureEvidenceListener.java
        │   └── tests/      FileUploadTest.java, DynamicLoadingTest.java
        └── resources/
            ├── config.properties
            ├── logback-test.xml
            ├── suites/regression.xml
            └── testdata/
                ├── test-data.json
                └── files/ sample-image.png, sample-image.jpg
```

TestNG is a compile-scope dependency because the page objects in `src/main` own the assertions.

## 6. Prerequisites

- JDK 21 (newer JDKs can run the build; CI uses Temurin 21)
- Maven 3.9+
- Google Chrome and/or Mozilla Firefox installed locally
- Internet access (the application under test is public; Selenium Manager downloads matching drivers on first run)

## 7. Configuration

Defaults live in [`src/test/resources/config.properties`](src/test/resources/config.properties).
Precedence (highest first): `-Dkey=value` → environment variable in UPPER_SNAKE_CASE → file.

| Property | Env variable | Default | Values |
|---|---|---|---|
| `browser` | `BROWSER` | `chrome` | `chrome`, `firefox` |
| `headless` | `HEADLESS` | `false` | `true` / `false` |
| `baseUrl` | `BASE_URL` | `https://the-internet.herokuapp.com` | URL |
| `explicitWaitSeconds` | `EXPLICIT_WAIT_SECONDS` | `15` | seconds |
| `pageLoadTimeoutSeconds` | `PAGE_LOAD_TIMEOUT_SECONDS` | `30` | seconds |
| `suite` (Maven) | — | `regression` | file name in `src/test/resources/suites` |

Headless runs use a fixed 1920×1080 viewport; headed runs maximize the window.

## 8. Running tests locally

```bash
mvn clean test                                   # Chrome, headed (defaults)
mvn clean test -Dbrowser=firefox                 # Firefox, headed
mvn clean test -Dbrowser=chrome -Dheadless=true  # Chrome, headless
BROWSER=firefox HEADLESS=true mvn clean test     # via environment variables
mvn clean test -Dtest=DynamicLoadingTest         # a single test class
mvn clean test -Dsuite=regression                # explicit suite file
```

The build fails (non-zero exit code) when any test fails.

## 9. Reports and evidence

```bash
mvn allure:report                                # HTML report -> target/site/allure-maven-plugin/
allure open target/site/allure-maven-plugin      # view it (Allure CLI), or:
mvn allure:serve                                 # build and open in one step
```

The report shows each test as business steps (from `@Step` on page methods), Feature/Story/Severity labels,
data-provider parameters, an Environment block (browser, headless, base URL, CI, OS, Java), and — on failure —
the screenshot and page source.

| Output | Location |
|---|---|
| Allure raw results | `target/allure-results/` |
| Allure HTML report | `target/site/allure-maven-plugin/` |
| Failure screenshots | `target/screenshots/<browser>/<Class>_<test>_<timestamp>.png` |
| Execution log | `target/logs/execution.log` |
| TestNG / Surefire reports | `target/surefire-reports/` |

## 10. CI/CD — GitHub Actions

Workflow: [`.github/workflows/gui-tests.yml`](.github/workflows/gui-tests.yml)

- **Triggers:** daily at **04:00 UTC** (`schedule`) and manual (`workflow_dispatch`).
- **Manual inputs:** `browser` = `all` | `chrome` | `firefox` (default `all`); `suite` (default `regression`).
- **Matrix:** `chrome`, `firefox` on `ubuntu-latest`, `fail-fast: false`, so one browser failing never cancels the other.
  Scheduled runs always use both.
- **Setup:** `actions/setup-java` (Temurin 21) with Maven dependency caching. Browsers come preinstalled on the runner image.
- **Execution:** `mvn test -Dbrowser=<matrix browser> -Dheadless=true`.
- **Evidence:** `allure:report` and the artifact upload run with `if: always()`, so reports survive failed tests.
  Each browser uploads `gui-test-results-<browser>` (Allure HTML + raw results, screenshots, logs, Surefire reports), kept 14 days.
- A failing test keeps the job red — failures are never masked.
- **Only Linux runners** are used.

Run manually: GitHub → **Actions** → **GUI Tests** → **Run workflow** → choose browser.
Download evidence: open the run → **Artifacts** → `gui-test-results-<browser>` → open `allure-maven-plugin/index.html`
through `allure open <folder>` (the report needs to be served, not opened as a local file).

## 11. Test data

[`src/test/resources/testdata/test-data.json`](src/test/resources/testdata/test-data.json):

```json
{
  "fileUpload":     [ { "fileName": "sample-image.png" }, { "fileName": "sample-image.jpg" } ],
  "dynamicLoading": [ { "expectedText": "Hello World!" } ]
}
```

- Add an upload case: put the file in `testdata/files/` and add a row to `fileUpload`.
- Each row becomes one test invocation (shown as a parameter in Allure).

## 12. Extending the framework

- **New page:** extend `BasePage`, keep locators `private static final By`, return the next page from actions,
  and add `verify…` methods built on `verifyText` / `verifyUrlEndsWith`.
- **New test:** extend `BaseTest`, chain page calls, take expected values from the data file.
- **New browser:** add a `BrowserType` constant and a `case` in `DriverFactory`.

## 13. Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `Unsupported browser '…'` | Use `chrome` or `firefox`. |
| `SessionNotCreatedException … unexpectedly closed with status 0` (Firefox) | Firefox was applying a pending self-update on launch. Open Firefox once or rerun. |
| `SessionNotCreated` for a browser that is not installed | Selenium Manager is not allowed to download browsers; install the browser. |
| Timeout waiting for an element | The public demo site can be slow; the message names the locator and URL. Check the screenshot. |

## 14. Requirements traceability

| ID | Requirement | Implementation | Verification |
|---|---|---|---|
| R-01 | Java + Selenium + TestNG + Maven | `pom.xml` | `mvn test` green locally |
| R-02 | Open File Upload | `HomePage.openFileUpload()`, `FileUploadPage.verifyPageOpened()` | URL ends `/upload` |
| R-03 | Upload a small image | `FileUploadPage.chooseFile()` (`sendKeys` on `#file-upload`), 79 B PNG / 776 B JPG | Data-driven rows pass |
| R-04 | Submit | `FileUploadPage.submit()` → `UploadResultPage` | Result page loads |
| R-05 | Verify upload | `UploadResultPage.verifyUploadSucceeded(name)` — heading `File Uploaded!` + exact name | Passed (Chrome, Firefox) |
| R-06 | Open Dynamic Loading | `HomePage.openDynamicLoading()`, `verifyPageOpened()` | URL ends `/dynamic_loading` |
| R-07 | Select Example 2 | `DynamicLoadingPage.openExample2()`, `verifyPageOpened()` | URL ends `/dynamic_loading/2` |
| R-08 | Click Start | `clickStart()` on `#start button` | Step in report |
| R-09 | Wait for loading to finish | `waitForLoadingToFinish()`: `#loading` invisible, `#finish h4` visible | Passed headed + headless |
| R-10 | Text exactly `Hello World!` | `verifyFinishText(expected)` — `assertEquals`, case-sensitive | Passed; forced mismatch fails with descriptive message |
| R-11 | Assertions in page classes, reusable, descriptive | `BasePage.verifyText/verifyUrlEndsWith`, page `verify…` methods; no `Assert` in tests | Code review + forced failure message |
| R-12 | POM, OOP/SOLID, fluent | `pages` package, `BasePage`, fluent returns | Code review |
| R-13 | Data-driven | JSON + `@DataProvider` | 2 upload rows + 1 dynamic row run |
| R-14 | Externalized config | `Config` (-D > env > file) | `-D` overrode env; env overrode file |
| R-15 | Browsers: Chrome, Firefox (local and CI) | `BrowserType`, `DriverFactory` | Both passed 3/3 locally, headed and headless |
| R-16 | Unsupported browser values rejected | `BrowserType.from()` | `-Dbrowser=xyz` rejected with message |
| R-17 | No browser hardcoded in tests | Config only | Tests contain no browser references |
| R-18 | Explicit synchronization | `BasePage` waits; implicit wait 0 | Code review |
| R-19 | Logging | SLF4J + Logback → console + `target/logs/execution.log` | Log produced |
| R-20 | Screenshot on failure | `FailureEvidenceListener` | Forced failure → PNG + Allure attachments (suite and `-Dtest` runs) |
| R-21 | HTML reporting | Allure, `@Step`, labels, environment | `allure:report` generated |
| R-22 | TestNG suite management | `suites/regression.xml`, `-Dsuite` | Suite run |
| R-23 | Daily schedule 04:00 UTC | `schedule` cron | Pending first GitHub run |
| R-24 | Manual run | `workflow_dispatch` + browser input | Pending first GitHub run |
| R-25 | Java + Maven in CI, headless | `setup-java` Temurin 21, `-Dheadless=true` | Pending first GitHub run |
| R-26 | Chrome + Firefox matrix, fail-fast off | `strategy.matrix`, `fail-fast: false` | Pending first GitHub run |
| R-27 | Artifacts kept on failure | `if: always()` on report + upload | Pending first GitHub run |
| R-28 | Linux runners only | `ubuntu-latest` only | Workflow review |

## 15. Known limitations

- The application under test is a public demo site; slowness or downtime fails tests (by design, no retries).
- Surefire is pinned to 3.5.x: Surefire 3.6+ runs TestNG on the JUnit Platform and no longer reads TestNG suite XML files.
