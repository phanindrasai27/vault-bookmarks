# Vault Bookmarks

Vault Bookmarks is an Android share target for people who want their links to become notes in a folder they control. It keeps links, your annotations and the excerpts you choose. Search works on those local records. Optional GitHub sync writes Markdown without a hosted bookmark service.

Use JDK 17 and Android SDK Platform 35. Configure the SDK path in `ANDROID_HOME` or Android Studio, then run `./gradlew testDebugUnitTest assembleDebug`. The debug APK is for local development. The checked-in [build evidence](evidence/android-unit-tests.json) records 84 passing unit tests. A fresh-install UI smoke test was not completed: the available Android emulator did not finish booting in the test environment. This source tree does not ship the original private APK, saved notes, screenshots, or evaluation data.

Links and annotations stay in your library until you enable sync. Fetching a link preview can contact its website. Extract search does not use a model. If you set up an optional provider, it can receive the question and retrieved passages for the requests you send. GitHub sync requires you to set your repository and token; it expects a `main` branch. This is a capture and extract search tool, not a general Obsidian sync engine or a benchmark of semantic search.

[Contributing](CONTRIBUTING.md) · [Changelog](CHANGELOG.md) · [License](LICENSE)
