package dev.vaultbookmarks.app.ask

import dev.vaultbookmarks.app.search.Retrieval

/** The words the model is told to send back when the clips do not answer the question. */
object Prompt {

    const val REFUSAL_TOKEN = "NOT_IN_CLIPS"

    fun build(question: String, hits: List<Retrieval.Hit>): String {
        val builder = StringBuilder()
        builder.append("You answer a question using only the notes below. They are passages from notes the user saved himself.\n\n")
        for ((index, hit) in hits.withIndex()) {
            builder.append("<note ").append(index + 1).append(">\n")
            builder.append("name: ").append(hit.clip.noteName).append('\n')
            builder.append("title: ").append(hit.clip.title).append('\n')
            builder.append("passage: ").append(hit.passage).append('\n')
            builder.append("</note ").append(index + 1).append(">\n\n")
        }
        builder.append("Rules:\n")
        builder.append("- Answer in at most three sentences.\n")
        builder.append("- Every sentence must end with the number of the note it came from, like [1] or [2].\n")
        builder.append("- Use only what the notes say. No outside knowledge, no guessing, no advice of your own.\n")
        builder.append("- If the notes do not answer the question, reply with exactly ")
        builder.append(REFUSAL_TOKEN).append(" and nothing else.\n\n")
        builder.append("Question: ").append(question.trim()).append('\n')
        return builder.toString()
    }
}
