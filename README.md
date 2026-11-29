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

| Scenario | Test method (Allure story) | Flow and verification |
|---|---|---|
| A1. Upload a small image | [`FileUploadTest`](src/test/java/com/seniorqc/gui/tests/FileUploadTest.java)`.uploadSmallImageSuccessfully` ("Upload a small QA reference image successfully") | Home → File Upload → choose `sample-image.png` (PNG, ~20 KB) → Upload → verify `File Uploaded!`, the exact file name and the `png` extension. |
| A2. Upload a large image | `FileUploadTest.uploadLargeImageSuccessfully` ("Upload a large QA reference image successfully") | Same flow with `sample-image.jpg` (JPG, ~238 KB, ~12× larger) → verify `File Uploaded!`, the exact file name and the `jpg` extension. |
| A3. Upload without a file (negative) | `FileUploadTest.uploadWithoutChoosingFileShowsError` ("Show an error when uploading without choosing a file") | Home → File Upload → click Upload with no file → verify the error page (see below). |
| B. Dynamic Loading | [`DynamicLoadingTest`](src/test/java/com/seniorqc/gui/tests/DynamicLoadingTest.java)`.showsWelcomeMessageAfterLoading` ("Verify dynamically loaded welcome message") | Home → Dynamic Loading → Example 2 → Start → wait for loading to finish → verify the text is exactly `Hello World!`. |

Observed application behavior the tests rely on (checked against the live site, not assumed):

- **Empty upload:** clicking Upload without choosing a file returns HTTP 500 and stays on `/upload`, showing the heading
  `Internal Server Error` and `No file was chosen. Please choose a file to upload.` (`#upload-error`), with no uploaded-file list.
  Selenium cannot read HTTP status codes, so the test verifies the visible heading, message, URL and the absence of `#uploaded-files`.
- **Upload size limit:** the site accepts files up to 2 MB; larger files are rejected with HTTP 413 `Files can be up to 2 MB.`
  The large test image (~238 KB) is well inside that limit.
- Both test images are QA-themed illustrations: `sample-image.png` 554×554 and `sample-image.jpg` 1939×1304.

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
  (`verifyUploadSucceeded`, `verifyUploadedFileName`, `verifyUploadedFileExtension`, `verifyNoFileChosenError`,
  `verifyFinishText`, `verifyPageOpened`) built on reusable `BasePage` helpers (`verifyText`, `verifyAbsent`, `verifyUrlEndsWith`).
  Every failure message states what was compared, the locator and the page URL, e.g.
  `Dynamic loading result text mismatch (locator By.xpath: //div[@id='finish']/h4, page …/dynamic_loading/2) expected [Hello World] but found [Hello World!]`.
  Tests contain no `Assert` calls — only the flow and the expected data.
- **Explicit synchronization only.** Implicit wait is 0; every interaction waits through `WebDriverWait`.
  Example 2's result element does not exist until loading completes, so it is located with a fresh
  `visibilityOfElementLocated` after `#loading` disappears. No `Thread.sleep`.
- **Locators.** IDs where the page provides them (`file-upload`, `file-submit`, `uploaded-files`, `upload-error`,
  `loading`); the two Home Page links use `href`-based CSS selectors (`a[href='/upload']`, `a[href='/dynamic_loading']`);
  everything else is XPath anchored on IDs or `href` (e.g. `//div[@id='finish']/h4`, `//a[@href='/dynamic_loading/2']`).
  No link-text, name, class or tag locators.
- **One `BrowserType` enum + one `DriverFactory` switch.** Adding a browser = one enum constant + one `case`.
- **Fresh browser per test**, always closed in `@AfterMethod(alwaysRun = true)`; `ThreadLocal` keeps it parallel-safe.
- **Screenshot on every failure (mandatory).** `FailureEvidenceListener` (an `IInvokedMethodListener`, registered with
  `@Listeners` on `BaseTest`, so it applies to every test class and every run mode) runs in `afterInvocation` — the moment
  TestNG marks a test method as failed (e.g. a failed `Assert`) and *before* `@AfterMethod` closes the browser. It captures the
  current browser state, attaches it to that test's Allure result (`Failure screenshot - …`, plus the page source) and saves
  it under `target/screenshots/<browser>/`. Capture errors are caught and logged, so the original assertion failure is
  always the reported result.
- **TestNG groups:** `upload` (all file-upload tests) and `dynamic-loading`, set with `@Test(groups = "…")` and usable
  with `-Dgroups=…`. Allure `@Feature`/`@Story` labels are separate report metadata and play no part in group filtering.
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
        .verifyFinishText(message.expectedText());
```

## 5. Project structure

```
selenium-gui-automation/
├── pom.xml
├── run-tests.sh / run-tests.bat                        local run (macOS/Linux / Windows): tests -> report -> open it
├── .github/workflows/gui-tests.yml
└── src/
    ├── main/java/com/seniorqc/gui/
    │   ├── config/   Config.java                       typed config, precedence -D > env > file
    │   ├── driver/   BrowserType.java                  chrome, firefox
    │   │             DriverFactory.java                browser options
    │   │             DriverManager.java                ThreadLocal lifecycle
    │   ├── pages/    BasePage.java, HomePage.java, FileUploadPage.java, UploadResultPage.java,
    │   │             UploadErrorPage.java, DynamicLoadingPage.java, DynamicLoadingExample2Page.java
    │   └── utils/    TestDataReader.java               reusable JSON reader + classpath file paths
    └── test/
        ├── java/com/seniorqc/gui/
        │   ├── base/       BaseTest.java               suite validation, browser per test
        │   ├── data/       TestDataProviders.java      @DataProvider methods + data records
        │   ├── listeners/  FailureEvidenceListener.java
        │   └── tests/      FileUploadTest.java, DynamicLoadingTest.java
        └── resources/
            ├── config.properties
            ├── logback-test.xml
            ├── suites/regression.xml
            └── testdata/
                ├── file-upload.json             upload images + empty-upload expectations
                ├── dynamic-loading.json         expected welcome message
                └── files/ sample-image.png (small), sample-image.jpg (large)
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

### Run tests and open the report (recommended)

macOS / Linux:

```bash
./run-tests.sh
./run-tests.sh -Dbrowser=firefox                   # Firefox
./run-tests.sh -Dheadless=true                     # headless
./run-tests.sh -Dbrowser=firefox -Dheadless=true   # Firefox, headless
```

Windows (Command Prompt):

```bat
run-tests.bat
run-tests.bat -Dbrowser=firefox
run-tests.bat -Dheadless=true
run-tests.bat -Dbrowser=firefox -Dheadless=true
```

In PowerShell, call it as `.\run-tests.bat` (same options).

Both scripts behave the same way:

1. Run `mvn clean test` with every option you pass appended (`-Dbrowser`, `-Dheadless`, `-Dtest`, `-Dgroups`, …).
   `clean` removes earlier results, so the report contains only this run.
2. Run `mvn allure:report` — also when tests failed.
3. Open `target/site/allure-maven-plugin/index.html` in the default browser (`open`/`xdg-open` on macOS/Linux,
   `start` on Windows). When the environment variable `CI=true` is set they never open a browser.
4. Exit with Maven's **test** exit code, so a failing run is still reported as failed. If the tests passed but the report
   could not be generated, they print an error and exit with `1`; if both fail, the test exit code is kept.

### Individual steps

| Goal | Command | Result |
|---|---|---|
| Run tests only (no HTML report) | `mvn clean test` | Raw Allure results in `target/allure-results/`; **no HTML report is generated or opened** |
| Generate the HTML report after a previous run | `mvn allure:report` (without `clean`, which would delete the results) | `target/site/allure-maven-plugin/index.html` |
| Open an existing report — macOS | `open target/site/allure-maven-plugin/index.html` | Opens in the default browser |
| Open an existing report — Linux | `xdg-open target/site/allure-maven-plugin/index.html` | Opens in the default browser |
| Open an existing report — Windows | Command Prompt: `start "" target\site\allure-maven-plugin\index.html`<br>PowerShell: `Invoke-Item target\site\allure-maven-plugin\index.html` | Opens in the default browser |

`mvn clean test allure:report` is not a substitute for the scripts: Maven stops at the failing test phase, so no report
would be generated when a test fails.

Where things are written:

| Output | Location |
|---|---|
| HTML report (single self-contained file) | `target/site/allure-maven-plugin/index.html` |
| Raw Allure results | `target/allure-results/` |
| Failure screenshots | `target/screenshots/<browser>/` |

Plain Maven commands (no report opening):

```bash
mvn clean test                                   # Chrome, headed (defaults)
mvn clean test -Dbrowser=firefox                 # Firefox, headed
mvn clean test -Dbrowser=chrome -Dheadless=true  # Chrome, headless
BROWSER=firefox HEADLESS=true mvn clean test     # via environment variables
mvn clean test -Dtest=DynamicLoadingTest         # a single test class
mvn clean test -Dgroups=upload                   # a TestNG group: upload | dynamic-loading
mvn clean test -Dsuite=regression                # explicit suite file
```

The build fails (non-zero exit code) when any test fails.

## 9. Reports and evidence

```bash
mvn allure:report                                # HTML report -> target/site/allure-maven-plugin/index.html
open target/site/allure-maven-plugin/index.html  # single self-contained file, opens without a server
```

**Raw results vs HTML report**

- `target/allure-results/` holds the **raw Allure results**: one `*-result.json` per test, `*-container.json` fixture files,
  attachments (screenshots, page sources) and `environment.properties`. They are written by `allure-testng` while the tests
  run and are machine-readable input, not something to open in a browser.
- `target/site/allure-maven-plugin/index.html` is the **generated HTML report** built from those raw results by
  `mvn allure:report`. It is configured as a single self-contained file (`singleFile`), so it can be opened directly
  from disk or from a downloaded CI artifact.

The report shows each test as business steps (from `@Step` on page methods), Feature/Story/Severity labels,
data-provider parameters, an Environment block (browser, headless, base URL, CI, OS, Java), and — on failure —
the screenshot and page source.

| Output | Location |
|---|---|
| Allure raw results | `target/allure-results/` |
| Allure HTML report | `target/site/allure-maven-plugin/` |
| Failure screenshots | `target/screenshots/<browser>/<TestClass>_<testMethod>_<data>_<yyyyMMdd-HHmmss-SSS>.png` (also attached to the failed test in Allure) |
| Execution log | `target/logs/execution.log` |
| TestNG / Surefire reports | `target/surefire-reports/` |

## 10. CI/CD — GitHub Actions

Workflow: [`.github/workflows/gui-tests.yml`](.github/workflows/gui-tests.yml)

- **Triggers:** daily at **07:00 UTC** (`cron: "0 7 * * *"`) and manual (`workflow_dispatch`).
  GitHub Actions interprets cron in UTC, so in Egypt the run starts at 09:00 Africa/Cairo during standard time (UTC+2)
  and at 10:00 during daylight saving time (UTC+3).
- **Manual inputs:** `browser` = `all` | `chrome` | `firefox` (default `all`); `suite` (default `regression`).
- **Matrix:** `chrome`, `firefox` on `ubuntu-latest`, `fail-fast: false`, so one browser failing never cancels the other.
  Scheduled runs always use both.
- **Setup:** `actions/setup-java` (Temurin 21) with Maven dependency caching. Browsers come preinstalled on the runner image.
- **Execution:** `mvn test -Dbrowser=<matrix browser> -Dheadless=true`.
- **Evidence:** `allure:report` and the artifact upload run with `if: always()`, so reports survive failed tests.
  Each browser uploads `gui-test-results-<browser>` (Allure HTML + raw results, failure screenshots, logs, Surefire reports), kept 14 days.
- CI never opens a browser or starts a report server; it only generates the report and uploads it.
- A failing test keeps the job red — failures are never masked.
- **Only Linux runners** are used.

Run manually: GitHub → **Actions** → **GUI Tests** → **Run workflow** → choose browser.
Download evidence: open the run → **Artifacts** → `gui-test-results-<browser>` → open `site/allure-maven-plugin/index.html`
directly in a browser; failure screenshots are in `screenshots/<browser>/`.

## 11. Test data

Reusable test data is externalized as JSON under `src/test/resources/testdata/` and supplied to tests by TestNG
`@DataProvider` methods. Tests contain no test data.

[`file-upload.json`](src/test/resources/testdata/file-upload.json):

```json
{
  "images": [
    { "fileName": "sample-image.png", "category": "small", "expectedExtension": "png",
      "description": "Small QA illustration (PNG, 554x554, ~20 KB)" },
    { "fileName": "sample-image.jpg", "category": "large", "expectedExtension": "jpg",
      "description": "Large QA illustration (JPG, 1939x1304, ~238 KB)" }
  ],
  "emptyUpload": [
    { "expectedHeading": "Internal Server Error",
      "expectedMessage": "No file was chosen. Please choose a file to upload." }
  ]
}
```

[`dynamic-loading.json`](src/test/resources/testdata/dynamic-loading.json):

```json
{ "welcomeMessages": [ { "expectedText": "Hello World!" } ] }
```

How it fits together:

1. [`TestDataReader.readList(file, section, Type.class)`](src/main/java/com/seniorqc/gui/utils/TestDataReader.java) is a
   generic reader: it loads a JSON file from the classpath, takes the named array section and maps every row to a Java
   record with Jackson. Every record field is required. It fails with a message naming the file, section, row and field
   when the file is missing, the JSON is malformed, the section is missing or empty, a field is missing or blank,
   a field is unknown (typo), or a value is invalid (e.g. a category other than `small`/`large`).
2. [`TestDataProviders`](src/test/java/com/seniorqc/gui/data/TestDataProviders.java) defines the records
   (`UploadImage`, `EmptyUploadExpectation`, `WelcomeMessage`) and the `@DataProvider`s: `smallImages` and `largeImages`
   read the same `images` section and select rows by `category`; `emptyUpload` and `welcomeMessages` read their sections.
3. `uploadSmallImageSuccessfully` and `uploadLargeImageSuccessfully` share one upload-and-verify flow; only the data set differs.

To add a case, add a JSON row (and, for uploads, put the file in `testdata/files/`). Each row becomes one test
invocation, shown as a parameter in Allure — no test code changes.

## 12. Extending the framework

- **New page:** extend `BasePage`, keep locators `private static final By` (prefer `By.id()`, then `href`/ID-anchored selectors),
  return the next page from actions, and add `verify…` methods built on `verifyText` / `verifyAbsent` / `verifyUrlEndsWith`.
- **New test:** extend `BaseTest`, chain page calls, take expected values from a JSON data file via a `@DataProvider`,
  and put it in a TestNG group (`upload`, `dynamic-loading` or a new one).
- **New browser:** add a `BrowserType` constant and a `case` in `DriverFactory`.

## 13. Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `Unsupported browser '…'` | Use `chrome` or `firefox`. |
| `SessionNotCreatedException … unexpectedly closed with status 0` (Firefox) | Firefox was applying a pending self-update on launch. Open Firefox once or rerun. |
| `SessionNotCreated` for a browser that is not installed | Selenium Manager is not allowed to download browsers; install the browser. |
| Timeout waiting for an element | The public demo site can be slow; the message names the locator and URL. Check the screenshot. |
| IntelliJ shows `Group 'dynamic-loading' is undefined.` | Not a TestNG/Maven error: IntelliJ's TestNG inspection *Undefined group name* only accepts groups listed in the inspection profile. The project ships that profile in `.idea/inspectionProfiles/` (`upload`, `dynamic-loading`); it is read when the project is opened, so reopen the project after pulling changes to it. When adding a group, add it there too (Alt+Enter on the group → *Add '…' as a defined test group* updates the file). |
| Upload of a file over 2 MB fails | The site rejects files over 2 MB with HTTP 413 `Files can be up to 2 MB.` Keep upload test files below 2 MB. |

## 14. Requirements traceability

| ID | Requirement | Implementation | Verification |
|---|---|---|---|
| R-01 | Java + Selenium + TestNG + Maven | `pom.xml` | `mvn test` green locally |
| R-02 | Open File Upload | `HomePage.openFileUpload()`, `FileUploadPage.verifyPageOpened()` | URL ends `/upload` |
| R-03 | Upload a small image | `uploadSmallImageSuccessfully`, `FileUploadPage.chooseFile()` (`sendKeys` on `#file-upload`), small PNG (~20 KB) | Passed (Chrome, Firefox) |
| R-04 | Submit | `FileUploadPage.submit()` → `UploadResultPage` | Result page loads |
| R-05 | Verify upload | `UploadResultPage.verifyUploadSucceeded()`, `verifyUploadedFileName()`, `verifyUploadedFileExtension()` | Passed (Chrome, Firefox) |
| R-06 | Open Dynamic Loading | `HomePage.openDynamicLoading()`, `verifyPageOpened()` | URL ends `/dynamic_loading` |
| R-07 | Select Example 2 | `DynamicLoadingPage.openExample2()`, `verifyPageOpened()` | URL ends `/dynamic_loading/2` |
| R-08 | Click Start | `clickStart()` on `//div[@id='start']/button` | Step in report |
| R-09 | Wait for loading to finish | `waitForLoadingToFinish()`: `loading` invisible, `//div[@id='finish']/h4` visible | Passed headed + headless |
| R-10 | Text exactly `Hello World!` | `verifyFinishText(expected)` — `assertEquals`, case-sensitive | Passed; forced mismatch fails with descriptive message |
| R-11 | Assertions in page classes, reusable, descriptive | `BasePage.verifyText/verifyUrlEndsWith`, page `verify…` methods; no `Assert` in tests | Code review + forced failure message |
| R-12 | POM, OOP/SOLID, fluent | `pages` package, `BasePage`, fluent returns | Code review |
| R-13 | Externalized, data-driven test data | JSON files + reusable `TestDataReader` + `@DataProvider` | All 4 tests run from JSON rows; invalid data gives clear errors |
| R-14 | Externalized config | `Config` (-D > env > file) | `-D` overrode env; env overrode file |
| R-15 | Browsers: Chrome, Firefox (local and CI) | `BrowserType`, `DriverFactory` | Both passed 4/4 locally, headed and headless |
| R-16 | Unsupported browser values rejected | `BrowserType.from()` | `-Dbrowser=xyz` rejected with message |
| R-17 | No browser hardcoded in tests | Config only | Tests contain no browser references |
| R-18 | Explicit synchronization | `BasePage` waits; implicit wait 0 | Code review |
| R-19 | Logging | SLF4J + Logback → console + `target/logs/execution.log` | Log produced |
| R-20 | Screenshot on every failure | `FailureEvidenceListener` (before browser teardown) | Temporary data mismatch → named PNG + attachment on the failed test |
| R-21 | HTML reporting | Allure, `@Step`, labels, environment | `allure:report` generated |
| R-22 | TestNG suite management | `suites/regression.xml`, `-Dsuite` | Suite run |
| R-23 | Daily schedule 07:00 UTC (09:00/10:00 Cairo) | `schedule` cron `0 7 * * *` | Pending first GitHub run |
| R-24 | Manual run | `workflow_dispatch` + browser input | Pending first GitHub run |
| R-25 | Java + Maven in CI, headless | `setup-java` Temurin 21, `-Dheadless=true` | Pending first GitHub run |
| R-26 | Chrome + Firefox matrix, fail-fast off | `strategy.matrix`, `fail-fast: false` | Pending first GitHub run |
| R-27 | Artifacts kept on failure | `if: always()` on report + upload | Pending first GitHub run |
| R-28 | Linux runners only | `ubuntu-latest` only | Workflow review |
| R-29 | Upload a large image | `uploadLargeImageSuccessfully`, large JPG (~238 KB, under the 2 MB site limit) | Passed (Chrome, Firefox) |
| R-30 | Empty upload shows an error | `uploadWithoutChoosingFileShowsError`, `UploadErrorPage.verifyNoFileChosenError()` | Passed (Chrome, Firefox) |
| R-31 | Local run opens the report | `run-tests.sh` (macOS/Linux), `run-tests.bat` (Windows); keep Maven's exit code, skip opening when `CI=true` | `run-tests.sh` verified on macOS (passing and failing runs); `run-tests.bat` not yet run on Windows |
| R-32 | Stable locators | IDs, `href`-based CSS for Home Page links, ID/`href`-anchored XPath | Project-wide search finds no link-text, name, class or tag locators |
| R-33 | TestNG groups consistent | `@Test(groups = "upload" / "dynamic-loading")` | `-Dgroups=upload` and `-Dgroups=dynamic-loading` run their tests |
