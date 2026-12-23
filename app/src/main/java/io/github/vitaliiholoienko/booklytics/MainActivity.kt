package io.github.vitaliiholoienko.booklytics

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.vitaliiholoienko.booklytics.ui.BooklyticsRoot
import io.github.vitaliiholoienko.booklytics.ui.theme.BooklyticsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge: the app draws under the status bar and the navigation bar.
        // `dark(...)` = light icons on a dark app, regardless of the system theme
        // (our app is always dark, so the default "follow system" would give dark icons on dark).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            BooklyticsTheme {
                BooklyticsRoot()
            }
        }
    }
}
