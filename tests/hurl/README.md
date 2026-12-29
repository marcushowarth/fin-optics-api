# Hurl API tests

Start the API (`mvn quarkus:dev`), then from the repo root:

    hurl --test --variables-file tests/hurl/local.env tests/hurl/*.hurl

Reports: add `--report-junit target/hurl.xml` or `--report-html target/hurl-report`.
Files run in parallel; keep each file independent. Order within a file is preserved.

On a cold start, run 01-smoke.hurl on its own first: it waits for the app, the other files do not.
