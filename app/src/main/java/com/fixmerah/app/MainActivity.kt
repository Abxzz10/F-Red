package com.fixmerah.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.fixmerah.app.data.FixEngine
import com.fixmerah.app.data.Store
import com.fixmerah.app.ui.AppRoot
import com.fixmerah.app.ui.theme.FixMerahTheme

/**
 * Satu-satunya Activity aplikasi. Semua layar adalah Composable yang
 * dinavigasikan lewat Navigation-Compose di dalam [AppRoot] — tidak perlu
 * Activity/Fragment terpisah per layar.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val store = remember { Store(applicationContext) }
            val fixEngine = remember { FixEngine(store) }
            FixMerahTheme {
                AppRoot(store = store, fixEngine = fixEngine)
            }
        }
    }
}
