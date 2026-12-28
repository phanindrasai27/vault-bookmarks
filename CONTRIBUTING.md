# Contributing

Vault Bookmarks is an Android app: share anything and it is saved, searchable on the phone, and
mirrored as Markdown notes into a GitHub repository you own.

**Where to start.** The open asks across this family, each with the command that decides it is done, are in [contributing.md](https://github.com/phanindrasai27/evidence/blob/main/contributing.md). This repository's own open asks are the issues labelled [`good first issue`](https://github.com/phanindrasai27/vault-bookmarks/labels/good%20first%20issue), and `kind:` and `size:` on each one say what it is and how long it should take.

## Set up

JDK 17 and Android SDK Platform 35 (`compileSdk 35`, `minSdk 26`). Gradle 8.10.2 comes from the
wrapper, so nothing else needs installing.

Before running Gradle, point `JAVA_HOME` at your JDK 17 installation and put its `bin` directory
first on `PATH`. In a macOS or Linux shell, for example:

```sh
export JAVA_HOME=/path/to/jdk-17
export PATH="$JAVA_HOME/bin:$PATH"
java -version
```

The version output should report `17`. On Windows, set `JAVA_HOME` to the JDK 17 directory and add
`%JAVA_HOME%\bin` first on `Path`. In Android Studio, select JDK 17 as the Gradle JDK.

```bash
git clone https://github.com/phanindrasai27/vault-bookmarks.git
cd vault-bookmarks
./gradlew testDebugUnitTest assembleDebug
```

Point `ANDROID_HOME` at your SDK, or open the project in Android Studio. The APK lands at
`app/build/outputs/apk/debug/app-debug.apk`; `adb install -r` puts it on a phone or an emulator. The
GitHub token, the repository and the model key are entered in the app's own Settings, not in the
build.

## Run the tests

```bash
./gradlew testDebugUnitTest   # the JVM suite
./gradlew assembleDebug       # the debug APK
./gradlew :app:testDebugUnitTest --tests "dev.vaultbookmarks.app.ScreenshotTest"   # render the screens
```

The third command makes the screenshot a UI pull request asks for. It is the same render CI runs
in the `unit-tests` job: `ScreenshotTest` draws the screens on the JVM from invented seed notes,
so no device and no real vault are involved. The PNGs land in `/tmp/shots/` (`01-today.png`,
`02-library.png`, and so on), outside the repository, and CI uploads that folder as the
`vault-bookmarks-screens` artifact. Attach the relevant PNG to the pull request. Do not commit
the renders from a normal run; copy one into `docs/screens/`, keeping its name, only when the
README image itself should change.

CI runs three jobs on every push and pull request (`.github/workflows/check.yml`):

- `unit-tests` builds the debug APK and runs the JVM suite.
- `report-pdf` rebuilds the paper's PDF with pandoc and wkhtmltopdf and compares its text with the committed one, so a change under `docs/paper/` can turn that job red on its own.
- `record-conformance` checks every results record under `docs/eval/noanswer-out/` against the per-item log beside it, so a change under `docs/eval/` can turn that job red on its own. It fails when it finds no records at all rather than passing on an empty directory.

A run can leave a record of itself:

```bash
python3 scripts/unit-test-evidence.py
```

That reads `app/build/test-results/testDebugUnitTest/`, takes the commit from git rather than from anyone typing it, and writes `evidence/android-unit-tests.json` with the test counts, the suite count and the debug APK. The file is generated: do not edit it by hand. The commit it names is the one whose code was built, so it is the parent of the commit that carries the file.

## What is where

```
app/src/main/java/dev/vaultbookmarks/app/capture/   share intents, HTML and link extraction, enrichment
app/src/main/java/dev/vaultbookmarks/app/classify/  on-phone classification, the queue and its worker
app/src/main/java/dev/vaultbookmarks/app/data/      the bookmark model, the store, preferences
app/src/main/java/dev/vaultbookmarks/app/llm/       the model call, and topic assignment from a controlled list
app/src/main/java/dev/vaultbookmarks/app/note/      the Markdown note and its slug
app/src/main/java/dev/vaultbookmarks/app/search/    retrieval over the saved clips
app/src/main/java/dev/vaultbookmarks/app/sync/      HTTP, the GitHub API, the sync worker
app/src/main/java/dev/vaultbookmarks/app/ask/       retrieval over the library, grounding, the prompt
app/src/main/java/dev/vaultbookmarks/app/ui/        the screens
app/src/test/java/                                  the JVM tests (28 files)
docs/                                               the evaluation, the reranker finding, the paper notes
evidence/                                           the unit-test report a claim in the docs points at
```

## What a good pull request looks like

- One concern per pull request, with `./gradlew testDebugUnitTest assembleDebug` passing.
- A change to capture, text extraction, Markdown or sync comes with a small invented fixture.
- A UI change comes with a screenshot from the debug build.
- Use invented notes and test accounts.

## One thing to keep in mind

Do not attach personal notes, screenshots of a real vault, credentials, or model transcripts to an
issue or a pull request.

## Claiming an issue

Comment on the issue with what you plan to do before you start, so two people do not write the same
patch. If your plan changes once you are in the code, say so there.

The code is MIT.
