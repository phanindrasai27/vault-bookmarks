package dev.vaultbookmarks.app.data

import android.content.Context

/** Where the notes go, and the little state the app keeps outside the bookmark list. */
class Prefs(context: Context) {

    private val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)

    var owner: String
        get() = prefs.getString(KEY_OWNER, DEFAULT_OWNER) ?: DEFAULT_OWNER
        set(value) = prefs.edit().putString(KEY_OWNER, value.trim()).apply()

    var repo: String
        get() = prefs.getString(KEY_REPO, DEFAULT_REPO) ?: DEFAULT_REPO
        set(value) = prefs.edit().putString(KEY_REPO, value.trim()).apply()

    var lastSync: String?
        get() = prefs.getString(KEY_LAST_SYNC, null)
        set(value) = prefs.edit().putString(KEY_LAST_SYNC, value).apply()

    var llmModel: String
        get() = prefs.getString(KEY_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
        set(value) = prefs.edit().putString(KEY_MODEL, value.trim().ifBlank { DEFAULT_MODEL }).apply()

    var llmBaseUrl: String
        get() = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        set(value) = prefs.edit().putString(KEY_BASE_URL, value.trim().ifBlank { DEFAULT_BASE_URL }).apply()

    /** The folder he picked for his vault, as a persisted tree uri, or null before he picks one. */
    var vaultTree: String?
        get() = prefs.getString(KEY_VAULT_TREE, null)
        set(value) = prefs.edit().putString(KEY_VAULT_TREE, value).apply()

    var lastSyncMessage: String?
        get() = prefs.getString(KEY_LAST_MESSAGE, null)
        set(value) = prefs.edit().putString(KEY_LAST_MESSAGE, value).apply()

    companion object {
        const val DEFAULT_OWNER = ""
        const val DEFAULT_REPO = ""
        private const val KEY_OWNER = "owner"
        private const val KEY_REPO = "repo"
        private const val KEY_LAST_SYNC = "last_sync"
        private const val KEY_LAST_MESSAGE = "last_message"
        private const val KEY_VAULT_TREE = "vault_tree"
        private const val KEY_MODEL = "llm_model"
        private const val KEY_BASE_URL = "llm_base_url"

        /** Checked against Groq's model list on 2026-12-21. */
        const val DEFAULT_MODEL = "qwen/qwen3.8-27b"
        const val DEFAULT_BASE_URL = "https://api.groq.com/openai/v1"
    }
}
