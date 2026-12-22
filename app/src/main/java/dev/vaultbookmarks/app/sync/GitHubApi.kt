package dev.vaultbookmarks.app.sync

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * The five calls a batch needs: where main is, what is already in the folder, the blobs, one tree,
 * one commit, and the ref. Batching through the trees API is what keeps a day's captures to one commit.
 */
class GitHubApi(
    private val token: String,
    private val owner: String,
    private val repo: String,
    private val http: Http = Http(),
) {

    data class Head(val commitSha: String, val treeSha: String)
    data class Entry(val path: String, val sha: String)

    private val base: String get() = "https://api.github.com/repos/$owner/$repo"

    fun head(): Head {
        val ref = call("GET", "$base/git/ref/heads/main", null)
        val commitSha = Json.parseToJsonElement(ref).jsonObject["object"]
            ?.jsonObject?.get("sha")?.jsonPrimitive?.contentOrNull
            ?: throw HttpException(0, "main has no commit")
        val commit = call("GET", "$base/git/commits/$commitSha", null)
        val treeSha = Json.parseToJsonElement(commit).jsonObject["tree"]
            ?.jsonObject?.get("sha")?.jsonPrimitive?.contentOrNull
            ?: throw HttpException(0, "commit $commitSha has no tree")
        return Head(commitSha, treeSha)
    }

    fun listNames(folder: String): List<String> {
        val response = http.request("GET", "$base/contents/$folder?ref=main", headers(), null)
        if (response.code == 404) return emptyList()
        if (!response.ok) throw HttpException(response.code, message(response))
        return Json.parseToJsonElement(response.body).jsonArray.mapNotNull {
            it.jsonObject["name"]?.jsonPrimitive?.contentOrNull
        }
    }

    fun blob(content: String): String {
        val body = buildJsonObject {
            put("content", content)
            put("encoding", "utf-8")
        }.toString()
        val response = call("POST", "$base/git/blobs", body)
        return Json.parseToJsonElement(response).jsonObject["sha"]?.jsonPrimitive?.contentOrNull
            ?: throw HttpException(0, "GitHub did not return a blob sha")
    }

    fun tree(baseTree: String, entries: List<Entry>): String {
        val body = buildJsonObject {
            put("base_tree", baseTree)
            put(
                "tree",
                buildJsonArray {
                    for (entry in entries) {
                        add(
                            buildJsonObject {
                                put("path", entry.path)
                                put("mode", "100644")
                                put("type", "blob")
                                put("sha", entry.sha)
                            }
                        )
                    }
                }
            )
        }.toString()
        val response = call("POST", "$base/git/trees", body)
        return Json.parseToJsonElement(response).jsonObject["sha"]?.jsonPrimitive?.contentOrNull
            ?: throw HttpException(0, "GitHub did not return a tree sha")
    }

    fun commit(message: String, treeSha: String, parents: List<String>): String {
        val body = buildJsonObject {
            put("message", message)
            put("tree", treeSha)
            put("parents", buildJsonArray { for (parent in parents) add(kotlinx.serialization.json.JsonPrimitive(parent)) })
        }.toString()
        val response = call("POST", "$base/git/commits", body)
        return Json.parseToJsonElement(response).jsonObject["sha"]?.jsonPrimitive?.contentOrNull
            ?: throw HttpException(0, "GitHub did not return a commit sha")
    }

    fun updateRef(sha: String) {
        val body = buildJsonObject {
            put("sha", sha)
            put("force", false)
        }.toString()
        call("PATCH", "$base/git/refs/heads/main", body)
    }

    data class FileContent(val sha: String, val text: String)

    /**
     * One note as it stands in the vault, with the blob sha an update has to carry. Null when the note
     * is not there. Only a note that already exists is ever read this way.
     */
    fun file(path: String): FileContent? {
        val response = http.request("GET", "$base/contents/${encode(path)}?ref=main", headers(), null)
        if (response.code == 404) return null
        if (!response.ok) throw HttpException(response.code, message(response))
        val root = Json.parseToJsonElement(response.body).jsonObject
        val sha = root["sha"]?.jsonPrimitive?.contentOrNull ?: return null
        val encoded = root["content"]?.jsonPrimitive?.contentOrNull.orEmpty().replace("\n", "")
        if (encoded.isBlank()) return FileContent(sha, "")
        val text = String(java.util.Base64.getDecoder().decode(encoded), Charsets.UTF_8)
        return FileContent(sha, text)
    }

    /**
     * Replace one note. Used for exactly one thing: putting the lines he highlighted into the note for
     * that source. A note is never rewritten from the app's copy, because `## What it says` and
     * `## Why I kept it` are his.
     */
    fun put(path: String, content: String, message: String, sha: String) {
        val body = buildJsonObject {
            put("message", message)
            put("content", java.util.Base64.getEncoder().encodeToString(content.toByteArray(Charsets.UTF_8)))
            put("sha", sha)
        }.toString()
        call("PUT", "$base/contents/${encode(path)}", body)
    }

    /** A note name can hold spaces, so each segment is escaped rather than pasted into the URL. */
    private fun encode(path: String): String =
        path.split("/").joinToString("/") { java.net.URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    /** For the Settings screen: says which repository the token can actually write to. */
    fun check(): String {
        val response = http.request("GET", "$base", headers(), null)
        if (!response.ok) throw HttpException(response.code, message(response))
        val root = Json.parseToJsonElement(response.body).jsonObject
        val fullName = root["full_name"]?.jsonPrimitive?.contentOrNull ?: "$owner/$repo"
        val canPush = root["permissions"]?.jsonObject?.get("push")?.jsonPrimitive?.contentOrNull == "true"
        return if (canPush) "$fullName, can write" else "$fullName, read only: the token needs Contents write"
    }

    private fun call(method: String, url: String, body: String?): String {
        val response = http.request(method, url, headers(), body)
        if (!response.ok) throw HttpException(response.code, message(response))
        return response.body
    }

    private fun message(response: Response): String {
        val fromBody = try {
            Json.parseToJsonElement(response.body).jsonObject["message"]?.jsonPrimitive?.contentOrNull
        } catch (e: Exception) {
            null
        }
        return when {
            fromBody != null -> "GitHub: $fromBody (${response.code})"
            response.code == 401 -> "GitHub: the token was rejected (401)"
            response.code == 403 -> "GitHub: the token is not allowed to do that (403)"
            response.code == 404 -> "GitHub: repository or branch not found (404)"
            else -> "GitHub returned ${response.code}"
        }
    }

    private fun headers(): Map<String, String> = mapOf(
        "Authorization" to "Bearer $token",
        "Accept" to "application/vnd.github+json",
        "X-GitHub-Api-Version" to "2022-11-28",
        "User-Agent" to "vault-bookmarks",
    )


}
