package dev.vaultbookmarks.app

import android.app.Application

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
    }
}
