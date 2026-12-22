package dev.vaultbookmarks.app.note

/** A filename the vault can hold: his names are sentence case, no punctuation, no slashes. */
object Slug {

    fun of(text: String, max: Int = 80): String {
        val builder = StringBuilder()
        var lastWasSpace = true
        for (char in text.trim()) {
            if (char.isLetterOrDigit()) {
                builder.append(char)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                builder.append(' ')
                lastWasSpace = true
            }
        }
        var out = builder.toString().trim().replace(Regex(" +"), " ")
        if (out.length > max) out = out.substring(0, max).trim()
        return out
    }
}
