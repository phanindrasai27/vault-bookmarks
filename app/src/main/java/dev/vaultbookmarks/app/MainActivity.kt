package dev.vaultbookmarks.app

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
        setContent {
            BookmarksTheme {
                Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                    BookmarksApp()
                }
            }
        }
    }

}
