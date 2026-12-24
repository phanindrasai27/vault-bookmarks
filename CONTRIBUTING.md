# Contributing

Vault Bookmarks is an Android app: share anything and it is saved, searchable on the phone, and
mirrored as Markdown notes into a GitHub repository you own.

## Set up

JDK 17 and Android SDK Platform 35 (`compileSdk 35`, `minSdk 26`). Gradle 8.10.2 comes from the
wrapper, so nothing else needs installing.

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
```

CI runs two jobs on every push and pull request (`.github/workflows/check.yml`). `unit-tests` builds the debug APK and runs the JVM suite. `report-pdf` rebuilds the paper's PDF with pandoc and wkhtmltopdf and compares its text with the committed one, so a change under `docs/paper/` can turn that job red on its own.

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
app/src/test/java/                                  the JVM tests (27 files)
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
