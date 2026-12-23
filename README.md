# Vault Bookmarks

Vault Bookmarks is an Android app for saving links as Markdown notes in a GitHub repository you own. You share a link from any app. The app fetches the page, pulls out its text, and writes one file per link into a folder in that repository. No bookmark service sits in the middle, and there is no account to create. It also searches what you saved, on the phone, with no network.

It was built for one person's phone, on Android 8.0 and up, and it ships as source you build yourself.

## Install

There is no Play Store listing and no release APK. Build it (see [Build](#build)) and install the debug APK:

    adb install -r app/build/outputs/apk/debug/app-debug.apk

The debug build is signed with the debug key. Keep it on your own phone; it is not a build to hand around.

## Use

**Save a link.** Share a link from Chrome, X, YouTube or any other app that shares text, and pick Bookmarks from the share sheet. The app is called Bookmarks in the launcher. A sheet opens with the link filled in. Add a line if you want one, tap the tags you want, tap Save. The page fetch and the sync happen after the sheet closes. A save made with no signal waits until there is one.

**Save without a share.** Tap + in Library, or Add a link on Home. A link already on the clipboard is filled in.

**Read.** Home shows one saved item a day, the same one all day. Library lists everything, filters by text or topic, and gives each item a state: waiting, in the vault, or failed with the reason. Topics lists your tags with counts.

**Ask.** Ask your clips takes a question, shows the passages that match, and, if you added a model key, a written answer checked against them.

**Settings** holds the GitHub token, the repository, the model key and the notes folder.

## What it does today

### Capture

- A share target for `text/plain`. Tracking parameters (`utm_*`, `?s=`, `?igsh=` and similar) are stripped, and the same URL saved twice is one item.
- When the share carries text you selected on the page, the app keeps it as a quote, separate from the page's own text. When a share carries only the selection and no link, which Chrome does, the sheet asks which saved clip it belongs to.
- A line and tags are optional. The link alone is enough to save.

### What it pulls off the page

- **Plain pages:** fetched with a phone browser user agent, following up to three redirects. Title from `og:title`, `twitter:title` or `<title>`. Author from a meta tag. Body text through a small regex HTML reader, capped at 20,000 characters.
- **X:** the post's text and author come from X's oEmbed endpoint, not from the page. If the post links to one other page, that page is fetched once and kept under the post in the same note, marked as the linked page. One hop, no crawling.
- **YouTube:** title and channel from YouTube's oEmbed. No transcript.
- **Instagram:** the link and your line. Meta's oEmbed needs an app token and no longer returns the caption, so the note says nothing was extracted.

### Tags

- Three at most, lower case. A rule table of 37 topics scores the title, your line and the text, and the platform is one of the tags.
- If you add a Groq key, the model picks from a fixed vocabulary of 52 topics at sync time instead, and the rules are the fallback.
- Tags you chose yourself are never replaced.

### The note

One file per link at `Sources/clippings/<Title>.md` in your repository:

    ---
    type: source
    kind: article
    author:
      - "[[Author]]"
    url: https://example.com/page
    created: 2026-12-23
    topics:
      - software
    tags:
      - written-by-vault-bookmarks
    ---

    ## What it says

    ## Why I kept it

    Your line.

    ## Clipped text

    Your highlight, as a quote, then the page's text.

`## What it says` and `## Why I kept it` are yours. The app writes the empty headings, puts your line under the second one, and never fills either heading in later.

### Sync

- GitHub REST API, one commit per sync, built through the trees API.
- Needs a token with Contents: write on that repository, and a `main` branch. Nothing else in the repo is touched.
- Saves queue offline and retry. A failed note says why, and Library can push it again.
- A highlight that arrives for a link already in the repo is inserted into that note, once. That is the only time the app edits a note it did not just write. It never rewrites the two headings above, and deleting a bookmark does not delete the note.
- No periodic background sync. It runs when you save, when you open the app with something waiting, or when you tap Sync now.

### Search and answers

- BM25 over passages of every clip that has text, plus every Markdown file in the notes folder you picked. Runs on the phone, no network. A vault read stops at 4,000 files and 2 MB per file, and skips dotfiles, `.obsidian`, `.trash` and `node_modules`.
- The Ask screen shows the three passages that match, each cited. It refuses when nothing scores, or when your question shares too little with what you saved, and says so before a model is called.
- With a Groq key, Ask it sends those passages to the model, then checks every sentence of the reply against the passage it cites and drops the ones it cannot check. An answer with nothing left is shown as a refusal.
- The notes folder is read only. The app never writes to it.

### Secrets

The GitHub token and the Groq key are encrypted with a key held by the Android keystore, and are decrypted in memory only for the request that needs them.

### What leaves the phone

- The URL you save, fetched once, plus the one outbound link of an X post.
- The GitHub API, when sync is on.
- Groq, if you add a key: for tags, the title, link, your line and up to 1,200 characters of the page; for an answer, your question and the passages shown.
- Nothing else. No analytics, no crash reporting, no other request.

## What it does not do yet

These three are being built right now and are not in this tree. They are listed so this file does not describe an app that does not exist.

- **Capture with zero typing.** Not in this tree: today a share opens the sheet and needs a tap on Save, with a line and tags optional.
- **Automatic categorisation in tiers.** Not in this tree: today tags come from one rule table, with one optional model pass at sync.
- **Offline search as its own surface.** Not in this tree: today the only full-text search is inside Ask, which answers a question with three cited passages. The search box in Library looks at titles, your lines, URLs and tags, not the clipped text.

And these are not built at all:

- Instagram captions and YouTube transcripts.
- The HTML reader is a heuristic, not a readability engine. Pages that need JavaScript, or that put the text behind a login, give little or nothing, and the note says so.
- Search matches words. A question phrased in your own words scores worse than one phrased in the page's words. It is not semantic search.
- One repository, one branch, one folder. No Obsidian sync engine, no multi-vault.
- No edit or delete propagation: changing or deleting a bookmark does not change or delete its note.
- No export of the local library. It lives in the app's private storage, and backup is off, so uninstalling loses the pending queue. The notes in the repo are the copy that survives.

## Build

JDK 17 and Android SDK Platform 35 (`compileSdk 35`, `minSdk 26`). Gradle 8.10.2 comes from the wrapper.

    git clone https://github.com/phanindrasai27/vault-bookmarks.git
    cd vault-bookmarks
    ./gradlew testDebugUnitTest assembleDebug

The APK lands at `app/build/outputs/apk/debug/app-debug.apk`. Point `ANDROID_HOME` at your SDK, or open the project in Android Studio. CI runs the same command on every push and pull request (`.github/workflows/check.yml`).

Each run can leave a record of itself:

    python3 scripts/unit-test-evidence.py

That reads `app/build/test-results/testDebugUnitTest/`, takes the commit from git rather than from anyone typing it, and writes `evidence/android-unit-tests.json` with the test counts, the suite count and the debug APK. The file is generated: do not edit it by hand. The commit it names is the one whose code was built, so it is the parent of the commit that carries the file.

The tests are JVM tests over the parts that have no Android in them: link normalisation, the HTML reader, oEmbed parsing, note building, tagging, tokenising, Markdown parsing, grounding and prompt building. There is no instrumented test yet, so the share sheet and the screens are checked by hand.

## Contribute

- Bugs and ideas: open an issue. The template asks for the app version, the Android version, a small example link and what you expected.
- Code: fork, branch, and keep `./gradlew testDebugUnitTest assembleDebug` passing. Add a test for anything that touches capture, text extraction, Markdown or sync. Fill in the PR template.
- Use invented notes and test accounts. No real vault contents, no screenshots of a real vault, no tokens, no model transcripts in issues or pull requests.
- Read [CONTRIBUTING.md](CONTRIBUTING.md) first. It is short.

## Changelog

See [CHANGELOG.md](CHANGELOG.md). The current version is 0.1.1, a source release candidate.

## Licence

MIT. See [LICENSE](LICENSE). The Gradle wrapper belongs to Gradle and carries its own licence; see [THIRD_PARTY.md](THIRD_PARTY.md).
