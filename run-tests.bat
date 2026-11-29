@echo off
rem Local runner (Windows): clean test run -> Allure HTML report -> open it in the default browser.
rem Extra arguments go to Maven, e.g. run-tests.bat -Dbrowser=firefox -Dheadless=true
rem Exit code is Maven's test exit code (non-zero when any test fails).
setlocal
pushd "%~dp0"

set "REPORT=target\site\allure-maven-plugin\index.html"

rem 'clean' removes target\allure-results, so the report only contains this run.
rem 'call' is required: mvn is mvn.cmd, and without 'call' this script would stop after Maven.
call mvn -B clean test %*
set "TEST_STATUS=%ERRORLEVEL%"

call mvn -B -q allure:report
if errorlevel 1 goto report_failed

if /i "%CI%"=="true" (
    echo CI detected: report generated at %REPORT% ^(not opened^).
) else (
    start "" "%REPORT%"
)
goto done

:report_failed
echo Allure report generation failed; see the Maven output above. 1>&2
if "%TEST_STATUS%"=="0" set "TEST_STATUS=1"

:done
popd
exit /b %TEST_STATUS%
