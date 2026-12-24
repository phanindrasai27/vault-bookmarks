# Vault Bookmarks

Vault Bookmarks is an Android app for keeping what you share. A link, a page, a selection, a photo, a PDF: share it and it is saved, with nothing to fill in. Everything lands in a library on the phone that searches the full text, and categories are assigned on the phone without a key and without a network. Links also become Markdown notes in a GitHub repository you own, one file each.

It was built for one person's phone, on Android 8.0 and up, and it ships as source you build yourself.

## Install

There is no Play Store listing and no release APK. Build it (see [Build](#build)) and install the debug APK:

    adb install -r app/build/outputs/apk/debug/app-debug.apk

The debug build is signed with the debug key. Keep it on your own phone; it is not a build to hand around.

## Use

**Share anything.** Pick Bookmarks from any share sheet and the share is saved before the receipt appears. There is no form and nothing to confirm. The receipt names what was saved, offers Undo, and goes away on its own after about two seconds. Undo removes a new item, or puts back the link that the share merged into.

**Save a selection.** Select text in an app that offers the selection menu and pick Save. The words become their own note, and the text stays where it was.

**Save a link without sharing.** Long-press the app icon and choose Save link, or put the Save link tile in quick settings. Both save the link on the clipboard without opening the app. The app is called Bookmarks in the launcher.

**Add one by hand.** + in Library, or Add a link on Home, opens the one screen with a form: a link, an optional line in your words, and tags. It is the only place a line can be typed or a tag chosen.

**Home.** One saved item a day, the same one all day. Add a link and the way into search are both here.

**Find.** Library searches the whole save: the title, the link, the domain, your line, your highlight, the page's text and the categories. Chips filter by category and by date. Anything with no category sits in Uncategorized rather than disappearing.

**Ask.** Open search from Home. Ask your clips takes a question, shows the passages that match, and, if you added a model key, a written answer checked against them.

**Settings** holds the GitHub token, the repository, the model key and the notes folder.

## The screens

These are rendered rather than staged: `check.yml` draws the app's own composables to PNGs on every push and
pull request and uploads them as an artifact, so a layout that breaks is visible in CI and not only in a
README nobody re-reads. The day the Today screen is drawn on is pinned in the test, so the images do not
change at midnight.

The files are numbered 01 to 07 with no 06, and that is deliberate rather than a missing file: 06 was the
capture sheet, which the harness cannot draw. The paragraph at the end of this section says why.

![Home](docs/screens/01-today.png)

**Home** is one saved item a day, the same one all day, chosen from everything in the library. It is
also where a link gets added by hand and where search starts.

![Library](docs/screens/02-library.png)

**Library** is the whole library: search across titles, links, your lines, your highlights, the page
text and the categories, with the items still waiting to reach the vault counted at the top and a Retry
for the ones that failed. Nothing is hidden for having no category.

![Library filtered by a category](docs/screens/03-library-topic.png)

The same library filtered to one topic, which is what a chip does.

![Topics](docs/screens/04-topics.png)

**Topics** shows what the on-phone classifier has actually assigned, with counts, so a wrong guess is
visible as a topic that grew where it should not have. The screen is headed "Topics" in the app, and
the chips in Library filter on the same list.

![Ask](docs/screens/05-ask.png)

**Ask** takes a question in your words and shows the passages that match before any model is involved.
With a model key, the written answer appears underneath and is checked against those same passages.

![Settings](docs/screens/07-settings.png)

**Settings** holds the four things the app needs from you: the GitHub token, the repository, the model
key, and the folder the notes are written to.

The capture sheet, 06 in that numbering, has no image: it is a modal bottom sheet in its own window, and
the harness's blank-frame assertion caught it rendering as a single colour. The test drops it rather
than shipping a black rectangle, and the assertion stays so the next screen that cannot be drawn fails
the build instead of landing in the README.

## What it does today

### Capture

- Share targets for `text/plain`, `text/html`, `image/*`, `video/*`, `audio/*` and `application/*`, `SEND_MULTIPLE` for several files at once, and `PROCESS_TEXT` for a selection from any app.
- Nothing is required to save. No title, no line, no tag, no confirmation.
- Tracking parameters are stripped from a link (`utm_*`, `?s=`, `?igsh=` and similar). The same link saved twice is one item, and a later highlight or file is merged into it. Captures with no link are never merged: two selections are two things you kept.
- A file is copied into the app's own storage as the share arrives, up to 10 files and 25 MB each. A file over the cap is skipped, and the capture is still saved without it.

### What it pulls off the page

- **Plain pages:** fetched with a phone browser user agent, following up to three redirects. Title from `og:title`, `twitter:title` or `<title>`. Author from a meta tag. Body text through a small regex HTML reader, capped at 20,000 characters.
- **X:** the post's text and author come from X's oEmbed endpoint, not from the page. If the post links to one other page, that page is fetched once and kept under the post in the same note, marked as the linked page. One hop, no crawling.
- **YouTube:** title and channel from YouTube's oEmbed. No transcript.
- **Instagram:** the link and your line. Meta's oEmbed needs an app token and no longer returns the caption, so the note says nothing was extracted.

### Categories

- Assigned on the phone, with no key and no network. The rule table has 37 word rules, 39 hosts and 8 path segments, 47 topics between them. It reads the host first, with the heaviest weight of the fields it scores, so a github.com link is software before a word of the page is read, then the path, the title, your line and the page's text.
- A host or title match stands on its own. One word in the body of a page is kept as a guess and queued for a second opinion.
- With a Groq key, a model picks from a fixed list of 52 topics. It runs when a capture arrives and again at sync, and its answer wins over the rules.
- The host is api.groq.com. Settings says so next to the key.
- What the model receives: the title, the link, your line if you wrote one, and at most 1,200 characters of the page's text.
- What the model cannot settle goes on a retry queue: 15 minutes, then 1 hour, 6 hours and a day, with up to 8 retries after the first try. The item keeps its guess, stays searchable, and is asked again when a key is saved or the page's text finally arrives.
- Tags you set yourself are never replaced.
- Uncategorized is a group in Library, not a failure. An item that went through and came back with nothing stays there.

### The note

`kind` is `article`, `video`, `post`, `note` or `file`. A capture with no link is a `note` and writes no `url` line at all; a capture that is a file is a `file`. The rest is the shape your vault already reads, one file per link at `Sources/clippings/<Title>.md` in your repository:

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
- A highlight that arrives for a link already in the repo is inserted into that note, once. That is the only time the app edits a note it did not just write.
- A capture with no link is never treated as a duplicate of another one, so two selections are two notes.
- No periodic background sync. It runs when you save, when you open the app with something waiting, or when you tap Sync now.

### Search and answers

- Library has its own index over every saved item, built on the phone: title, link, domain, your line, your highlight, the page's text and the categories. It matches whole words and word starts, shows the line around the match, and a save is findable the moment it lands, before its page is fetched or a category exists.
- The Ask screen is separate and answers a question. It runs BM25 over passages of every clip that has text, plus every Markdown file in the notes folder you picked, and shows three cited passages. It refuses when nothing scores, or when your question shares too little with what you saved, and says so before a model is called.
- With a Groq key, Ask it sends those passages to the model, then checks every sentence of the reply against the passage it cites and drops the ones it cannot check. An answer with nothing left is shown as a refusal.
- A vault read stops at 4,000 files and 2 MB per file, and skips dotfiles, `.obsidian`, `.trash` and `node_modules`. The notes folder is read only. The app never writes to it.

### Secrets

The GitHub token and the Groq key are encrypted with a key held by the Android keystore, and are decrypted in memory only for the request that needs them.

### What leaves the phone

- The URL you save, fetched once, plus the one outbound link of an X post.
- The GitHub API, when sync is on.
- api.groq.com, if you add a key: for categories, the title, link, your line and up to 1,200 characters of the page; for an answer, your question and the passages shown.
- Nothing else. A shared file is never uploaded. There is no analytics and no crash reporting.

## What it does not do

- **A shared file stays on the phone.** It is copied into the app's storage and never reaches the repository, so the note does not link it and uninstalling the app loses it. Any capture that carries a file gets a `## Files` section in its note naming each file and saying it is kept on the phone and not in the vault, written whatever else the capture carries: a browser share can bring a link and a file together, and the note would otherwise say nothing about the file. When the capture is nothing but a file, the note's own text says it is a file and not a page, and that the note points at nothing you can open from here.
- Instagram captions and YouTube transcripts.
- The HTML reader is a heuristic, not a readability engine. Pages that need JavaScript, or that put the text behind a login, give little or nothing, and the note says so.
- Search matches words. A question phrased in your own words scores worse than one phrased in the page's. Neither search is semantic.
- One repository, one branch, one folder. No Obsidian sync engine, no multi-vault.
- No edit or delete propagation: changing or deleting a bookmark does not change or delete its note.
- No export of the library. It lives in the app's private storage and backup is off, so uninstalling loses whatever has not reached the repo.
- No instrumented test. The share payloads, the classifier, the library index and the note builder are covered by JVM tests; the screens are checked by hand.
- No release build and no signed APK for anyone else.

## Build

JDK 17 and Android SDK Platform 35 (`compileSdk 35`, `minSdk 26`). Gradle 8.10.2 comes from the wrapper.

    git clone https://github.com/phanindrasai27/vault-bookmarks.git
    cd vault-bookmarks
    ./gradlew testDebugUnitTest assembleDebug

The APK lands at `app/build/outputs/apk/debug/app-debug.apk`. Point `ANDROID_HOME` at your SDK, or open the project in Android Studio. CI runs the same command on every push and pull request (`.github/workflows/check.yml`).

Each run can leave a record of itself:

    python3 scripts/unit-test-evidence.py

That reads `app/build/test-results/testDebugUnitTest/`, takes the commit from git rather than from anyone typing it, and writes `evidence/android-unit-tests.json` with the test counts, the suite count and the debug APK. The file is generated: do not edit it by hand. The commit it names is the one whose code was built, so it is the parent of the commit that carries the file.

The tests are JVM tests over the parts that have no Android in them: link normalisation, the HTML reader, oEmbed parsing, note building, tagging, tokenising, Markdown parsing, grounding, prompt building, share payloads, text captures, the classifier and the library index. There is no instrumented test yet, so the share target and the screens are checked by hand.

## Contribute

- Bugs and ideas: open an issue. The template asks for the app version, the Android version, a small example link and what you expected.
- Code: fork, branch, and keep `./gradlew testDebugUnitTest assembleDebug` passing. Add a test for anything that touches capture, text extraction, Markdown or sync. Fill in the PR template.
- Use invented notes and test accounts. No real vault contents, no screenshots of a real vault, no tokens, no model transcripts in issues or pull requests.
- Read [CONTRIBUTING.md](CONTRIBUTING.md) first. It is short.

## Changelog

See [CHANGELOG.md](CHANGELOG.md). The current version is 0.1.1, a source release candidate.

## Licence

MIT. See [LICENSE](LICENSE). The Gradle wrapper belongs to Gradle and carries its own licence; see [THIRD_PARTY.md](THIRD_PARTY.md).
