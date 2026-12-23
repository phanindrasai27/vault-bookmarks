package dev.vaultbookmarks.app

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * What a share sent, handed to the capture sheet. A share can arrive while the app is already open,
 * so this is a flow rather than an intent extra read once.
 */
object CaptureBus {

    /**
     * `highlight` is the text he selected on the page before sharing it, when the share was a
     * selection. It is his judgment about the page, not the page, so it travels separately.
     */
    data class Shared(val url: String, val text: String, val fromShare: Boolean, val highlight: String? = null)

    private val _incoming = MutableStateFlow<Shared?>(null)
    val incoming: StateFlow<Shared?> = _incoming

    /**
     * The in-app add action. `prefill` is the link that was on the clipboard at the moment he tapped,
     * read by the caller while its own window had focus: a read from inside the sheet can come back
     * empty, because the sheet is a second window and Android refuses the clipboard to a window that
     * does not have focus yet.
     */
    fun manual(prefill: String? = null) {
        _incoming.value = Shared(url = prefill.orEmpty(), text = "", fromShare = false)
    }

    fun clear() {
        _incoming.value = null
    }
}
