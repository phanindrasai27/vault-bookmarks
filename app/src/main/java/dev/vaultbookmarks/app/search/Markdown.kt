package dev.vaultbookmarks.app.search

/**
 * A markdown note from his vault, turned into something a question can be matched against. Pure
 * functions on purpose: the vault is his, so the parsing has to be explainable and testable without a
 * phone or a folder.
 */
object Markdown {

    /** A dollar sign, so a replacement group can be written without a string template. */
    private const val DOLLAR = "$"

    data class Note(val path: String, val name: String, val title: String, val text: String)

    fun parse(path: String, raw: String): Note? {
        val body = stripFrontmatter(raw)
        val text = readable(body)
        if (text.isBlank()) return null
        val name = path.substringAfterLast('/').removeSuffix(".md").ifBlank { path }
        return Note(path = path, name = name, title = titleOf(body) ?: name, text = text)
    }

    /** A frontmatter line: `key: value`, or a bare `key:` with its values on the lines below. */
    private val KEY = Regex("^[A-Za-z_][A-Za-z0-9_ .-]*:.*$")

    /**
     * The vault's own frontmatter, which is his metadata and not part of what a question matches.
     *
     * A note that opens with a horizontal rule also opens with `---`, so a leading `---` is not enough
     * to call it frontmatter: the block has to look like one. It does when its first non-blank line is
     * a `key:` line and the block is mostly such lines, which a rule between paragraphs never is.
     */
    fun stripFrontmatter(raw: String): String {
        val trimmed = raw.trimStart('\uFEFF')
        if (!trimmed.startsWith("---")) return raw
        val lines = trimmed.lines()
        if (lines.first().trim() != "---") return raw
        val end = lines.drop(1).indexOfFirst { it.trim() == "---" }
        if (end < 0) return raw
        val block = lines.subList(1, end + 1)
        val first = block.firstOrNull { it.isNotBlank() } ?: return raw
        if (!KEY.matches(first.trim())) return raw
        val keyed = block.count { KEY.matches(it.trim()) }
        if (keyed * 2 < block.size) return raw
        return lines.drop(end + 2).joinToString("\n")
    }

    fun titleOf(body: String): String? =
        body.lines().firstOrNull { it.startsWith("# ") }?.removePrefix("# ")?.trim()?.ifBlank { null }

    /** Markdown down to the words: headings keep their text, links keep their label, code keeps its code. */
    fun readable(body: String): String {
        val out = StringBuilder()
        var inFence = false
        for (line in body.lines()) {
            if (line.trimStart().startsWith("```")) {
                inFence = !inFence
                continue
            }
            if (inFence) {
                out.append(line.trim()).append('\n')
                continue
            }
            var text = line
            text = text.replace(Regex("!\\[\\[([^]]+)]]"), " ")
            text = text.replace(Regex("!\\[([^]]*)]\\([^)]*\\)"), " ")
            text = text.replace(Regex("\\[\\[([^]|]+)\\|([^]]+)]]"), "${DOLLAR}2")
            text = text.replace(Regex("\\[\\[([^]]+)]]"), "${DOLLAR}1")
            text = text.replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "${DOLLAR}1")
            text = text.replace(Regex("^\\s{0,3}#{1,6}\\s+"), "")
            text = text.replace(Regex("^\\s{0,3}>\\s?"), "")
            text = text.replace(Regex("^\\s{0,3}[-*+]\\s+"), "- ")
            text = text.replace("**", "").replace("__", "").replace("`", "")
            text = text.replace(Regex("^\\s*\\|"), "").replace(Regex("\\|\\s*$"), "")
            out.append(text.trim()).append('\n')
        }
        return out.toString().replace(Regex("\\n{3,}"), "\n\n").trim()
    }
}
