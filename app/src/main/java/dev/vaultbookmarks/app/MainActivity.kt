package dev.vaultbookmarks.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import dev.vaultbookmarks.app.ui.BookmarksApp
import dev.vaultbookmarks.app.ui.BookmarksTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Graph.init(applicationContext)
        // A share is consumed once. A recreated activity hands the same intent back, and reading it
        // again would reopen the sheet after he has already saved.
        if (savedInstanceState == null) CaptureBus.fromIntent(intent)
        setContent {
            BookmarksTheme {
                Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                    BookmarksApp()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        CaptureBus.fromIntent(intent)
    }
}
