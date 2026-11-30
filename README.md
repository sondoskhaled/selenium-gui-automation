# selenium-gui-automation

GUI test automation for [the-internet.herokuapp.com](https://the-internet.herokuapp.com/) with Java, Selenium WebDriver,
TestNG, Maven and Allure. Runs locally on Chrome or Firefox and daily on GitHub Actions.

## 1. Project Overview

| Test | What it verifies |
|---|---|
| `FileUploadTest.uploadSmallImageSuccessfully` | Uploads `sample-image.png` (~20 KB) and checks `File Uploaded!`, the exact file name and the `png` extension |
| `FileUploadTest.uploadLargeImageSuccessfully` | Same with `sample-image.jpg` (~238 KB) and the `jpg` extension |
| `FileUploadTest.uploadWithoutChoosingFileShowsError` | Clicks Upload with no file and checks the site's error page: `Internal Server Error` / `No file was chosen. Please choose a file to upload.` |
| `DynamicLoadingTest.showsWelcomeMessageAfterLoading` | Dynamic Loading → Example 2 → Start, waits for loading to finish and checks the text is exactly `Hello World!` |

Design in brief:

- **Page Object Model with a fluent API**; assertions live in the page classes (`verify…` methods), tests only describe the flow.
- **Explicit waits only** (implicit wait is 0, no `Thread.sleep`).
- **Test data in JSON** (`src/test/resources/testdata/`), supplied through TestNG `@DataProvider`s.
- **Screenshot on every failure**, saved to disk and attached to the Allure result.
- Supported browsers: **Chrome and Firefox** only. The site rejects uploads over 2 MB (HTTP 413), so test files stay below that.

## 2. Tech Stack

| Area | Tool | Version |
|---|---|---|
| Language | Java | 21 |
| Build | Maven | 3.9+ |
| Browser automation | Selenium WebDriver (drivers via Selenium Manager) | 4.54.0 |
| Test runner | TestNG | 7.12.0 |
| Reporting | Allure (allure-testng / allure-maven / Allure Report) | 2.35.6 / 3.2.0 / 2.46.2 |
| Test data | Jackson (JSON) | 2.23.0 |
| Logging | SLF4J + Logback | 2.0.20 / 1.6.8 |
| CI | GitHub Actions (`ubuntu-latest`) | — |

## 3. Quick Start / Prerequisites

You need:

- JDK 21 and Maven 3.9+ on the `PATH`
- Google Chrome and/or Mozilla Firefox installed (browsers are never downloaded automatically; drivers are)
- Internet access (the application under test is public)

```bash
git clone https://github.com/sondoskhaled/selenium-gui-automation.git
cd selenium-gui-automation
./run-tests.sh            # Windows: run-tests.bat
```

This runs all tests on Chrome and opens the Allure report when done.

Configuration defaults are in [`src/test/resources/config.properties`](src/test/resources/config.properties) and can be
overridden with `-Dkey=value` or an environment variable (`BROWSER`, `HEADLESS`, …):

| Property | Default | Values |
|---|---|---|
| `browser` | `chrome` | `chrome`, `firefox` |
| `headless` | `false` | `true`, `false` |
| `baseUrl` | `https://the-internet.herokuapp.com` | URL |
| `explicitWaitSeconds` | `15` | seconds |
| `pageLoadTimeoutSeconds` | `30` | seconds |

## 4. Running Tests Locally

### Scripts: run tests, then build and open the report

| OS | Script |
|---|---|
| macOS / Linux | `./run-tests.sh` |
| Windows (Command Prompt) | `run-tests.bat` |
| Windows (PowerShell) | `.\run-tests.bat` |

Any Maven option can be appended to either script:

```bash
./run-tests.sh                                     # all tests, Chrome
./run-tests.sh -Dbrowser=firefox                   # all tests, Firefox
./run-tests.sh -Dbrowser=firefox -Dheadless=true   # Firefox, headless
./run-tests.sh -Dgroups=upload                     # one TestNG group
```

```bat
run-tests.bat
run-tests.bat -Dbrowser=firefox
run-tests.bat -Dbrowser=firefox -Dheadless=true
run-tests.bat -Dgroups=upload
```

Each script runs `mvn clean test`, then `mvn allure:report` (also when tests fail), then opens
`target/site/allure-maven-plugin/index.html`. It exits with Maven's test exit code, so a failing run stays a failed run,
and it never opens a browser when `CI=true`.

### Maven commands (tests only, no report)

```bash
mvn clean test                                   # all tests, Chrome
mvn clean test -Dbrowser=firefox                 # Firefox
mvn clean test -Dheadless=true                   # headless
mvn clean test -Dsuite=regression                # TestNG suite file: src/test/resources/suites/<name>.xml
mvn clean test -Dgroups=upload                   # TestNG group: upload | dynamic-loading
mvn clean test -Dtest=DynamicLoadingTest         # a single test class
```

`regression` is the default (and currently the only) suite. The build fails when any test fails.

### Allure report without the scripts

```bash
mvn allure:report                                # build the HTML report from the last run (do not add 'clean')
```

Open `target/site/allure-maven-plugin/index.html`:

| OS | Command |
|---|---|
| macOS | `open target/site/allure-maven-plugin/index.html` |
| Linux | `xdg-open target/site/allure-maven-plugin/index.html` |
| Windows (Command Prompt) | `start "" target\site\allure-maven-plugin\index.html` |
| Windows (PowerShell) | `Invoke-Item target\site\allure-maven-plugin\index.html` |

`mvn clean test allure:report` does not produce a report when a test fails (Maven stops at the test phase); use the
scripts or run the two commands separately.

## 5. GitHub Actions

Workflow: [`.github/workflows/gui-tests.yml`](.github/workflows/gui-tests.yml) (Ubuntu runners, Java 21, headless).

**Scheduled run:** every day at **09:37 AM Africa/Cairo time** (`cron: "37 9 * * *"` with `timezone: "Africa/Cairo"`),
on Chrome and Firefox, using the `regression` suite. Scheduled runs only use the default branch (`main`), may start
late when GitHub Actions is busy, and GitHub disables them in a public repository after 60 days without repository activity.

**Manual run:**

1. Open the repository on GitHub → **Actions** → **GUI Tests**.
2. Click **Run workflow** and choose the inputs:

   | Input | Options | Default |
   |---|---|---|
   | `browser` | `all`, `chrome`, `firefox` | `all` (Chrome and Firefox) |
   | `suite` | TestNG suite file name in `src/test/resources/suites/` (without `.xml`) | `regression` |

3. Click **Run workflow**. Each browser runs as its own job; one failing browser does not cancel the other.

The Allure report is generated and artifacts are uploaded **even when tests fail**. A failing test keeps the job red.

## 6. Reports & Artifacts

### Local output

| Output | Location |
|---|---|
| Allure HTML report (single self-contained file) | `target/site/allure-maven-plugin/index.html` |
| Raw Allure results (input for the report) | `target/allure-results/` |
| Failure screenshots | `target/screenshots/<browser>/` |
| Execution log | `target/logs/execution.log` |
| TestNG / Surefire reports | `target/surefire-reports/` |

### GitHub Actions artifacts

Each run uploads one artifact per browser, kept for **14 days**: `gui-test-results-chrome` and `gui-test-results-firefox`.

1. Open the workflow run → scroll to **Artifacts** → click `gui-test-results-<browser>` to download the zip.
2. Extract it (macOS: double-click; Windows: right-click → **Extract All**; Linux: `unzip gui-test-results-<browser>.zip -d gui-test-results`).
3. Open **`site/allure-maven-plugin/index.html`** in a browser — no server needed.

Contents of the extracted artifact:

```
site/allure-maven-plugin/index.html   Allure HTML report
allure-results/                       raw Allure results
screenshots/<browser>/                failure screenshots (only when a test failed)
logs/execution.log                    execution log
surefire-reports/                     TestNG/Surefire reports (its index.html is TestNG's report, not Allure's)
```

## 7. Project Structure

```
selenium-gui-automation/
├── pom.xml
├── run-tests.sh / run-tests.bat          local run: tests -> Allure report -> open it
├── .github/workflows/gui-tests.yml       CI: scheduled + manual runs
├── .idea/inspectionProfiles/             shared IntelliJ profile (declares TestNG groups upload, dynamic-loading)
└── src/
    ├── main/java/com/seniorqc/gui/
    │   ├── config/    Config              -D > environment variable > config.properties
    │   ├── driver/    BrowserType, DriverFactory, DriverManager
    │   ├── pages/     BasePage, HomePage, FileUploadPage, UploadResultPage, UploadErrorPage,
    │   │              DynamicLoadingPage, DynamicLoadingExample2Page
    │   └── utils/     TestDataReader      reusable JSON test-data reader
    └── test/
        ├── java/com/seniorqc/gui/
        │   ├── base/       BaseTest                   browser per test, Allure environment
        │   ├── data/       TestDataProviders          @DataProvider methods + data records
        │   ├── listeners/  FailureEvidenceListener    screenshot + page source on failure
        │   └── tests/      FileUploadTest, DynamicLoadingTest
        └── resources/
            ├── config.properties
            ├── logback-test.xml
            ├── suites/regression.xml
            └── testdata/
                ├── file-upload.json       images (small/large) + empty-upload expectations
                ├── dynamic-loading.json   expected welcome message
                └── files/                 sample-image.png (small), sample-image.jpg (large)
```
