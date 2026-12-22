package dev.vaultbookmarks.app.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import dev.vaultbookmarks.app.search.Markdown

/**
 * His vault, read through the folder he picked. The app never asks for a token to read his own notes
 * and never writes to them: it opens the tree once, remembers the permission, and reads markdown.
 */
object VaultFolder {

    const val MAX_FILES = 4000
    private const val MAX_BYTES = 2_000_000

    /**
     * What the folder gave. `capped` says the walk stopped at MAX_FILES, because reporting a truncated
     * read as "4,000 notes" tells him his vault is smaller than it is and hides what it never saw.
     * `uris` maps each note's path to the document URI that opens it, so a citation can open his file.
     */
    data class Read(val notes: List<Markdown.Note>, val uris: Map<String, String>, val capped: Boolean)

    private class Sink {
        val notes = ArrayList<Markdown.Note>()
        val uris = HashMap<String, String>()
        var files = 0
    }

    fun read(context: Context, tree: Uri): Read {
        val sink = Sink()
        walk(context, tree, "", sink, HashSet())
        return Read(sink.notes, sink.uris, capped = sink.files >= MAX_FILES)
    }

    private fun walk(context: Context, tree: Uri, prefix: String, sink: Sink, seen: MutableSet<String>) {
        if (sink.files >= MAX_FILES) return
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
        )
        // A SecurityException means the grant is gone, which is a different thing from an unreadable
        // folder: it is passed up so the screen can say the folder has to be picked again.
        val cursor = try {
            context.contentResolver.query(children, projection, null, null, null)
        } catch (e: SecurityException) {
            throw e
        } catch (e: Exception) {
            null
        } ?: return
        cursor.use { c ->
            while (c.moveToNext() && sink.files < MAX_FILES) {
                val id = c.getString(0) ?: continue
                val name = c.getString(1) ?: continue
                val mime = c.getString(2).orEmpty()
                if (!seen.add(id)) continue
                if (name.startsWith(".")) continue
                val path = if (prefix.isEmpty()) name else "$prefix/$name"
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    if (name == ".obsidian" || name == ".trash" || name == "node_modules") continue
                    walk(context, tree, path, sink, seen)
                    continue
                }
                if (!name.endsWith(".md", ignoreCase = true)) continue
                val uri = DocumentsContract.buildDocumentUriUsingTree(tree, id)
                val raw = readText(context, uri) ?: continue
                sink.files += 1
                Markdown.parse(path, raw)?.let { note ->
                    sink.notes.add(note)
                    sink.uris[path] = uri.toString()
                }
            }
        }
    }

    /** Reads up to MAX_BYTES, because one stray huge file in a vault must not take the app down. */
    private fun readText(context: Context, uri: Uri): String? = try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            while (out.size() < MAX_BYTES) {
                val read = stream.read(buffer)
                if (read <= 0) break
                out.write(buffer, 0, minOf(read, MAX_BYTES - out.size()))
            }
            out.toString("UTF-8")
        }
    } catch (e: SecurityException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
