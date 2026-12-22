package dev.vaultbookmarks.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0E1013),
    primaryContainer = Color(0xFF1B2A41),
    onPrimaryContainer = Color(0xFFD7E3FF),
    secondary = Color(0xFF9AA7B8),
    onSecondary = Color(0xFF0E1013),
    background = Color(0xFF0E1013),
    onBackground = Color(0xFFE6E8EC),
    surface = Color(0xFF14171C),
    onSurface = Color(0xFFE6E8EC),
    surfaceVariant = Color(0xFF1D2129),
    onSurfaceVariant = Color(0xFFB4BCC8),
    outline = Color(0xFF39404B),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF0E1013),
)

@Composable
fun BookmarksTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Typography(), content = content)
}
