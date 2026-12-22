package dev.vaultbookmarks.app.capture

import dev.vaultbookmarks.app.data.Bookmark

/**
 * Tagging, as a rule table rather than a model: deterministic, testable, and free to run on the
 * phone. Topics are lower-case, at most three, and reuse the words his vault already uses
 * (`topics` in the schema) before inventing any.
 */
object Tagger {

    private data class Rule(val topic: String, val words: List<String>)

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

    fun suggest(bookmark: Bookmark, limit: Int = 3): List<String> {
        val title = bookmark.title.lowercase()
        val line = bookmark.line.lowercase()
        val body = bookmark.text.orEmpty().take(4000).lowercase()

        val scored = RULES.mapNotNull { rule ->
            var score = 0
            for (word in rule.words) {
                val pattern = Regex("\\b" + Regex.escape(word) + "\\b")
                if (pattern.containsMatchIn(title)) score += 3
                if (pattern.containsMatchIn(line)) score += 2
                if (pattern.containsMatchIn(body)) score += 1
            }
            if (score > 0) rule.topic to score else null
        }.sortedByDescending { it.second }

        val topics = mutableListOf<String>()
        val platform = bookmark.platform
        if (platform != null && platform in PLATFORM_TOPICS) topics.add(platform)
        for ((topic, _) in scored) {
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
}
