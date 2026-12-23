package dev.vaultbookmarks.app.capture

import dev.vaultbookmarks.app.data.Bookmark
import java.net.URI

/**
 * Tier one of categorization: a rule table, not a model. Deterministic, testable, free, and it runs on
 * the phone with no key and no connection, so every capture can get a category even offline.
 *
 * What it reads, strongest first: the host (a github.com link is software before a word of the page is
 * read), then the path, then the title, then the line he wrote, then the page's text. It scores only
 * against words his vault already uses, so a new category is never invented on the phone.
 */
object Tagger {

    private data class Rule(val topic: String, val words: List<String>)

    private data class Host(val topic: String, val hosts: List<String>)

    private data class PathRule(val topic: String, val segments: List<String>)

    private val HOSTS = listOf(
        Host("software", listOf("github.com", "gitlab.com", "stackoverflow.com", "sourcegraph.com", "npmjs.com", "crates.io", "pkg.go.dev")),
        Host("startups", listOf("news.ycombinator.com", "ycombinator.com", "indiehackers.com")),
        Host("research", listOf("arxiv.org", "paperswithcode.com", "semanticscholar.org", "ssrn.com", "nature.com", "science.org", "pubmed.ncbi.nlm.nih.gov")),
        Host("ai", listOf("huggingface.co", "openai.com", "anthropic.com", "deepmind.google")),
        Host("android", listOf("developer.android.com", "f-droid.org", "apkmirror.com", "play.google.com")),
        Host("kotlin", listOf("kotlinlang.org")),
        Host("python", listOf("python.org", "pypi.org", "realpython.com")),
        Host("rust", listOf("rust-lang.org")),
        Host("data", listOf("databricks.com", "snowflake.com", "towardsdatascience.com", "kaggle.com", "dbtlabs.com")),
        Host("obsidian", listOf("obsidian.md")),
        Host("note-taking", listOf("roamresearch.com", "notion.so", "logseq.com", "evernote.com", "capacities.io")),
        Host("books", listOf("goodreads.com", "openlibrary.org", "standardebooks.org")),
        Host("reading", listOf("longreads.com", "longform.org", "aldaily.com")),
        Host("writing", listOf("medium.com", "substack.com", "ghost.org", "every.to")),
        Host("learning", listOf("coursera.org", "udemy.com", "khanacademy.org", "edx.org", "brilliant.org", "mit.edu")),
        Host("career", listOf("linkedin.com", "glassdoor.co.in", "levels.fyi", "naukri.com", "indeed.com")),
        Host("investing", listOf("zerodha.com", "groww.in", "moneycontrol.com", "valueresearchonline.com", "nseindia.com", "bseindia.com")),
        Host("economics", listOf("rbi.org.in", "imf.org", "worldbank.org")),
        Host("health", listOf("who.int", "mayoclinic.org", "healthline.com")),
        Host("psychology", listOf("psychologytoday.com")),
        Host("philosophy", listOf("plato.stanford.edu", "iep.utm.edu", "dailystoic.com")),
        Host("film", listOf("imdb.com", "letterboxd.com", "rottentomatoes.com")),
        Host("music", listOf("spotify.com", "bandcamp.com", "soundcloud.com")),
        Host("cooking", listOf("seriouseats.com", "allrecipes.com", "food52.com", "hebbarskitchen.com", "vegrecipesofindia.com")),
        Host("travel", listOf("tripadvisor.com", "booking.com", "makemytrip.com", "ixigo.com")),
        Host("design", listOf("dribbble.com", "behance.net", "figma.com")),
        Host("security", listOf("krebsonsecurity.com", "schneier.com", "portswigger.net")),
        Host("linux", listOf("kernel.org", "ubuntu.com", "archlinux.org", "lwn.net")),
        Host("math", listOf("mathworld.wolfram.com", "oeis.org")),
        Host("physics", listOf("physicsworld.com", "quantamagazine.org")),
        Host("language", listOf("duolingo.com", "wiktionary.org")),
        Host("law", listOf("indiankanoon.org", "scotusblog.com")),
        Host("management", listOf("hbr.org", "mckinsey.com")),
        Host("history", listOf("historytoday.com", "smithsonianmag.com")),
        Host("poetry", listOf("poetryfoundation.org")),
        Host("art", listOf("artsy.net", "metmuseum.org")),
        Host("privacy", listOf("eff.org", "privacyguides.org")),
        Host("science", listOf("scientificamerican.com", "newscientist.com")),
        Host("politics", listOf("thehindu.com", "indianexpress.com", "bbc.com", "reuters.com", "apnews.com")),
    )

    private val PATHS = listOf(
        PathRule("writing", listOf("blog", "blogs", "essay", "essays", "post", "posts", "article", "articles")),
        PathRule("software", listOf("docs", "doc", "api", "reference", "sdk", "releases", "issues", "pull")),
        PathRule("research", listOf("paper", "papers", "abs", "pdf", "publication", "publications")),
        PathRule("cooking", listOf("recipe", "recipes", "food", "kitchen")),
        PathRule("career", listOf("careers", "career", "jobs", "job", "hiring")),
        PathRule("learning", listOf("course", "courses", "tutorial", "tutorials", "learn", "guide", "guides")),
        PathRule("books", listOf("book", "books", "review", "reviews")),
        PathRule("travel", listOf("travel", "trip", "trips", "hotel", "hotels", "flights")),
    )

    private val RULES = listOf(
        Rule("rust", listOf("rust", "cargo", "borrow checker", "crates.io")),
        Rule("python", listOf("python", "pandas", "numpy", "django", "fastapi")),
        Rule("javascript", listOf("javascript", "typescript", "node.js", "react", "npm")),
        Rule("kotlin", listOf("kotlin", "jetpack", "compose")),
        Rule("android", listOf("android", "play store", "apk")),
        Rule("ai", listOf("ai", "llm", "language model", "gpt", "claude", "transformer", "neural", "embedding", "inference", "fine-tune", "rag", "agent", "machine learning", "deep learning")),
        Rule("data", listOf("data", "database", "sql", "postgres", "analytics", "pipeline", "databricks")),
        Rule("software", listOf("software", "code", "programming", "compiler", "api", "library", "framework", "open source")),
        Rule("linux", listOf("linux", "ubuntu", "bash", "kernel", "cli")),
        Rule("security", listOf("security", "vulnerability", "exploit", "encryption", "password", "phishing")),
        Rule("privacy", listOf("privacy", "surveillance", "tracking", "gdpr")),
        Rule("obsidian", listOf("obsidian", "vault", "markdown", "bases", "canvas")),
        Rule("note-taking", listOf("note-taking", "note taking", "notes", "second brain", "zettelkasten", "pkm")),
        Rule("productivity", listOf("productivity", "workflow", "habit", "focus", "deep work", "todo", "gtd")),
        Rule("writing", listOf("writing", "writer", "essay", "prose", "newsletter", "blog")),
        Rule("reading", listOf("reading", "read", "bookshelf", "book list")),
        Rule("books", listOf("book", "novel", "author", "memoir", "fiction")),
        Rule("philosophy", listOf("philosophy", "philosopher", "stoic", "stoicism", "seneca", "marcus aurelius", "epictetus", "existential", "kierkegaard", "nietzsche")),
        Rule("ethics", listOf("ethics", "moral", "morality", "virtue", "utilitarian")),
        Rule("psychology", listOf("psychology", "cognitive", "behavior", "behaviour", "bias", "anxiety", "therapy", "mental")),
        Rule("science", listOf("science", "research", "study", "physics", "biology", "experiment", "paper")),
        Rule("health", listOf("health", "sleep", "exercise", "nutrition", "diet", "fitness", "running", "gym")),
        Rule("money", listOf("money", "salary", "savings", "budget", "spending", "expense")),
        Rule("investing", listOf("investing", "invest", "stock", "market", "portfolio", "mutual fund", "nifty", "sensex")),
        Rule("economics", listOf("economics", "economy", "inflation", "gdp", "trade", "policy")),
        Rule("career", listOf("career", "job", "hiring", "interview", "resume", "recruiter", "promotion", "layoff")),
        Rule("startups", listOf("startup", "founder", "funding", "venture", "yc", "bootstrapped", "saas")),
        Rule("product", listOf("product", "roadmap", "user research", "ux", "customer", "feature")),
        Rule("design", listOf("design", "typography", "interface", "layout", "figma", "visual")),
        Rule("learning", listOf("learning", "learn", "tutorial", "course", "teach", "practice", "skill")),
        Rule("decisions", listOf("decision", "decide", "choice", "tradeoff", "trade-off", "judgment")),
        Rule("reflection", listOf("reflection", "reflect", "journal", "year in review", "resolution", "goals")),
        Rule("values", listOf("values", "meaning", "purpose", "identity", "character")),
        Rule("travel", listOf("travel", "trip", "flight", "hotel", "itinerary", "visa")),
        Rule("music", listOf("music", "album", "song", "playlist", "band")),
        Rule("film", listOf("film", "movie", "cinema", "director", "series", "documentary")),
        Rule("cooking", listOf("recipe", "cooking", "food", "kitchen", "restaurant")),
    )

    private val PLATFORM_TOPICS = setOf("x", "instagram", "youtube", "linkedin", "reddit", "bluesky", "threads")

    /** Every word this table can produce. The model is asked for the same list, so the two agree. */
    val vocabulary: Set<String>
        get() = (RULES.map { it.topic } + HOSTS.map { it.topic } + PATHS.map { it.topic }).toSet()

    const val HOST_WEIGHT = 6
    const val PATH_WEIGHT = 2
    const val TITLE_WEIGHT = 3
    const val LINE_WEIGHT = 2
    const val BODY_WEIGHT = 1
    private const val BODY_CAP = 3
    private const val PATH_CAP = 2

    /**
     * What the capture already carries, scored per topic, strongest first. No network, no key, no clock:
     * the same bookmark always scores the same.
     */
    fun scores(bookmark: Bookmark): List<Pair<String, Int>> {
        val title = bookmark.title.lowercase()
        val line = bookmark.line.lowercase()
        val body = bookmark.text.orEmpty().take(4000).lowercase()
        val host = Links.host(bookmark.url)
        val path = pathSegments(bookmark.url)
        val totals = LinkedHashMap<String, Int>()

        fun add(topic: String, points: Int) {
            if (points > 0) totals[topic] = (totals[topic] ?: 0) + points
        }

        for (rule in HOSTS) {
            if (rule.hosts.any { host == it || host.endsWith("." + it) }) add(rule.topic, HOST_WEIGHT)
        }
        for (rule in PATHS) {
            val hits = path.count { it in rule.segments }
            add(rule.topic, minOf(hits, PATH_CAP) * PATH_WEIGHT)
        }
        for (rule in RULES) {
            var score = 0
            for (word in rule.words) {
                val pattern = Regex("\\b" + Regex.escape(word) + "\\b")
                if (pattern.containsMatchIn(title)) score += TITLE_WEIGHT
                if (pattern.containsMatchIn(line)) score += LINE_WEIGHT
                val inBody = pattern.findAll(body).count()
                if (inBody > 0) score += minOf(inBody, BODY_CAP) * BODY_WEIGHT
            }
            add(rule.topic, score)
        }
        return totals.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    fun suggest(bookmark: Bookmark, limit: Int = 3): List<String> {
        val topics = mutableListOf<String>()
        val platform = bookmark.platform
        if (platform != null && platform in PLATFORM_TOPICS) topics.add(platform)
        for ((topic, _) in scores(bookmark)) {
            if (topics.size >= limit) break
            if (!topics.contains(topic)) topics.add(topic)
        }
        return topics.take(limit)
    }

    /** A topic he types himself: lower case, letters, digits and dashes, single spaces. */
    fun clean(raw: String): String = raw.trim().lowercase()
        .replace(Regex("[^a-z0-9\\s-]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(30)

    private fun pathSegments(url: String): List<String> = try {
        URI(url).path.orEmpty().lowercase().split('/').filter { it.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }
}
