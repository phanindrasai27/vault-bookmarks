package dev.vaultbookmarks.app

import android.app.Application
import androidx.work.testing.WorkManagerTestInitHelper

/**
 * The application the screenshot test runs under.
 *
 * The real one enqueues its classify worker the moment the process starts, which needs WorkManager
 * up. In a real process WorkManager's own initialiser runs first; under Robolectric nothing starts
 * it, so this starts the test WorkManager before anything else can ask for it. Debug builds only.
 */
class TestApp : Application() {
    override fun onCreate() {
        WorkManagerTestInitHelper.initializeTestWorkManager(this)
        super.onCreate()
    }
}
