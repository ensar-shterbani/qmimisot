# Qmimi Sot — CI/CD Documentation

This document describes the automated GitHub Actions Continuous Integration (CI) setup for **Qmimi Sot** and the manual GitHub repository settings required to enforce it.

---

## 1. CI Architecture

The pipeline is designed for **GitHub Free** using GitHub-hosted `ubuntu-latest` runners, the project's Gradle Wrapper (`9.5.0`), and minimal runner minutes.

Instead of splitting build, unit tests, and lint into separate parallel jobs—which would duplicate JVM startup, Gradle configuration, and Android compilation—all verification tasks run in a **single Gradle invocation** inside one job (`verify`). This leverages Gradle's configuration cache (`org.gradle.configuration-cache=true` in `gradle.properties`) and avoids redundant initialization.

---

## 2. Workflow Files and Responsibilities

| File | Responsibility |
| :--- | :--- |
| `.github/workflows/ci.yml` | Main Android CI workflow: builds the debug APK, runs local JVM unit tests, runs Android Lint, and uploads failure reports or the debug APK. |

---

## 3. Jobs and Purpose

### Job: `verify` (Display Name: `Verify Android Debug Build, Tests & Lint`)
* **Runner:** `ubuntu-latest`
* **JDK:** Eclipse Temurin JDK 21 (compatible with Gradle 9.5.0 and AGP 9.3.3; bytecode targets Java 11 per `app/build.gradle.kts`).
* **Permissions:** `contents: read` (least privilege; no write access or secrets required).
* **Purpose:**
  1. Ensures the `:app` module compiles cleanly and produces `app-debug.apk`.
  2. Executes all local JVM unit tests in `app/src/test`.
  3. Runs Android Lint on the `debug` variant and fails on lint errors.
  4. Uploads HTML/XML reports on failure for debugging, or the `app-debug.apk` on success (retained for 7 days).

> **Note on Branch Protection:** The job display name **`Verify Android Debug Build, Tests & Lint`** is the exact status check name to mark as required in GitHub Branch Protection.

---

## 4. Workflow Triggers & Concurrency

The workflow in `.github/workflows/ci.yml` triggers on:
* **`pull_request`** targeting `main` (`opened`, `synchronize`, `reopened`) — validates all feature/fix branches (`feature/*`, `fix/*`, `refactor/*`, `task/*`, `bug/*`, `issue/*`, `bugfix/*`) when a PR is opened or updated.
* **`push`** to `main` — validates commits after merging into `main`.
* **`workflow_dispatch`** — allows manual runs from the GitHub Actions UI.

**Security:** Uses `pull_request` (never `pull_request_target`), so untrusted PR code cannot access repository write permissions or secrets.

**Concurrency:**
```yaml
concurrency:
  group: ${{ github.workflow }}-${{ github.event.pull_request.number || github.ref }}
  cancel-in-progress: true
```
When new commits are pushed to an open PR, any in-progress run for that same PR is automatically cancelled to save CI minutes.

---

## 5. Gradle Tasks Executed

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --stacktrace --no-daemon
```

| Task | Purpose |
| :--- | :--- |
| `:app:assembleDebug` | Compiles Kotlin/Compose sources and resources, and packages `app/build/outputs/apk/debug/app-debug.apk`. |
| `:app:testDebugUnitTest` | Runs all JUnit tests in `app/src/test/` against the `debug` build variant. |
| `:app:lintDebug` | Runs Android Lint on `:app` (`debug` variant). Fails the workflow on any lint `Error`. |

* **Why `--no-daemon`?** Prevents the Gradle daemon from lingering in an ephemeral CI container and saves memory.
* **Why `chmod +x ./gradlew`?** Repositories developed on Windows often commit `gradlew` without the Unix executable bit; this step prevents `Permission denied` on Linux runners.

---

## 6. How Caching Works

Caching is handled by **`gradle/actions/setup-gradle@v4`**, which automatically:
* Caches `~/.gradle/caches` and `~/.gradle/wrapper` using keys derived from Gradle wrapper and build-script hashes.
* Cleans up unused cache entries before saving, keeping cache size well within GitHub Free's 10 GB limit.

---

## 7. Interpreting Failed Checks

When a CI run fails on a Pull Request:
1. Open the **Checks** tab on the PR and click **Verify Android Debug Build, Tests & Lint**.
2. Inspect the `Build, run unit tests, and run Android Lint` step output (`--stacktrace` prints full failure details).
3. If a test or lint check failed, scroll to the **Artifacts** section at the bottom of the workflow summary to download:
   * **`unit-test-report`**: Open `index.html` in a browser to see failing test cases and stack traces.
   * **`lint-report-debug`**: Open `lint-results-debug.html` to see exact file/line lint errors.

---

## 8. Reproducing CI Checks Locally

Run the exact same Gradle tasks locally before pushing:

**Windows (PowerShell):**
```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --stacktrace
```

**macOS / Linux:**
```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --stacktrace
```

---

## 9. Manual GitHub Branch Protection Setup (Required)

> **Important:** Creating `.github/workflows/ci.yml` does **not** automatically protect `main` or block failing PRs. You must configure Branch Protection manually in GitHub.

1. Go to your GitHub repository → **Settings** → **Branches** (or **Rules** → **Rulesets**).
2. Click **Add branch protection rule** (under *Branch protection rules*).
3. Set **Branch name pattern** to: `main`
4. Enable the following settings:
   * **Require a pull request before merging** (checked)
     * *Require approvals:* `0` for solo development (or `1` if collaborating).
     * *Dismiss stale pull request approvals when new commits are pushed* (recommended if using approvals).
   * **Require status checks to pass before merging** (checked)
     * **Require branches to be up to date before merging** (checked — ensures PRs are tested against the latest `main`).
     * Search for and select: **`Verify Android Debug Build, Tests & Lint`** *(Note: A status check only appears in this search box after the workflow has run at least once on GitHub).*
   * **Require conversation resolution before merging** (checked).
   * **Do not allow bypassing the above settings** (recommended, even for admins, to prevent accidental direct pushes).
   * **Allow force pushes:** **Unchecked** (prevents rewriting `main` history).
   * **Allow deletions:** **Unchecked** (prevents deleting `main`).
5. Under **Settings → General → Pull Requests**, choose a merge strategy:
   * **Recommended:** **Squash and merge** (keeps `main` history clean with one commit per PR) or **Rebase and merge**.

---

## 10. Static Analysis Evaluation & Future Improvements

### Why Detekt Was Not Added Yet
* **Current state:** The repository uses **Gradle 9.5.0**, **AGP 9.3.3** (with built-in Kotlin support), and **Kotlin 2.2.10**, and currently contains only template source files.
* **Evaluation:** Detekt 1.x has known compatibility friction with Kotlin 2.2+ and AGP 9.x's built-in Kotlin plugin. Adding it now would risk build instability and maintenance overhead before feature code exists.
* **Recommendation:** Re-evaluate adding **Detekt** (2.x) or **ktlint** once core application packages are populated and plugin compatibility with AGP 9.3.x / Kotlin 2.2.x is verified.

### Future CI Enhancements (When Needed)
1. **Gradle Wrapper Validation:** Add `gradle/actions/wrapper-validation@v4` if external contributors are added.
2. **Dependency Verification:** Generate `gradle/verification-metadata.xml` (`./gradlew --write-verification-metadata sha256`) for supply-chain security.
3. **Release Build Verification:** Add `:app:assembleRelease` once signing/ProGuard rules are configured.
4. **Instrumented Tests:** Add Gradle Managed Devices (GMD) on `ubuntu-latest` with KVM if UI tests require emulator execution (avoiding slow manual AVD scripts in the PR critical path).
