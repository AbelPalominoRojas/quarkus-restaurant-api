---
name: verify
description: Run the quality gate for quarkus-restaurant-api — Spotless format check, compilation and the full test suite — and summarize failures with file:line. Use before committing, after finishing a feature or refactor, or when the user asks to check the build.
allowed-tools: Bash(mvn *), Bash(docker info*)
---

# Verify

Run these steps in order from the project root. Stop at the first failing step and report.

1. **Format** — `mvn -q spotless:check`
   - On failure: list the files, then ask whether to run `mvn -q spotless:apply`. Do not apply silently.
2. **Docker** — `docker info --format '{{.ServerVersion}}'`
   - Tests use SQL Server Dev Services. If Docker is not running, say so and skip step 3 instead of reporting test failures.
3. **Build + tests** — `mvn -B verify`
   - Use a timeout of at least 10 minutes; the first run pulls the SQL Server image.

## Report

Use this shape, nothing longer:

```
Format:  ✅ / ❌ (N files)
Compile: ✅ / ❌
Tests:   ✅ X passed / ❌ X passed, Y failed, Z errors
```

Then, for each failure: `path/File.java:line` — test or compiler message (one line), and a one-sentence probable cause.

## Rules

- Never claim success without the command output that shows it.
- Do not edit code during verify unless the user asks; propose fixes instead.
- Do not skip tests (`-DskipTests`) to make the build green.
- If a failure is a test written intentionally for a known roadmap bug (see `learning-step`), label it as **expected (roadmap phase N)**.
