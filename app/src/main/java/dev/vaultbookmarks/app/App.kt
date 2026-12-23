package dev.vaultbookmarks.app

import android.app.Application
import dev.vaultbookmarks.app.classify.ClassifyWork

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        // A process that died between writing the row and queueing the drain would otherwise leave the
        // item waiting for a tap. This needs no repository, no key and no connection.
        ClassifyWork.enqueue(this)
    }
}
