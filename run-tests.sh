#!/usr/bin/env bash
# Local runner: clean test run -> Allure HTML report -> open it in the default browser.
# Extra arguments go to Maven, e.g. ./run-tests.sh -Dbrowser=firefox -Dheadless=true
# Exit code is Maven's test exit code (non-zero when any test fails).
set -u
cd "$(dirname "$0")"

REPORT="target/site/allure-maven-plugin/index.html"

# 'clean' removes target/allure-results, so the report only contains this run.
mvn -B clean test "$@"
test_status=$?

if mvn -B -q allure:report; then
    if [ "${CI:-false}" = "true" ]; then
        echo "CI detected: report generated at $REPORT (not opened)."
    elif command -v open >/dev/null 2>&1; then
        open "$REPORT"
    elif command -v xdg-open >/dev/null 2>&1; then
        xdg-open "$REPORT" >/dev/null 2>&1 &
    else
        echo "Report generated at $REPORT"
    fi
else
    echo "Allure report generation failed." >&2
    [ "$test_status" -eq 0 ] && test_status=1
fi

exit "$test_status"
