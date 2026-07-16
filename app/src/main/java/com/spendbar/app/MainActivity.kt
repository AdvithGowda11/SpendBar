package com.spendbar.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Phase 1 screen: just enough UI to grant notification access and check status.
 * The real spend screen comes in Phase 4.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    SetupScreen(
                        isGranted = ::isNotificationAccessGranted,
                        onGrantClick = ::openNotificationAccessSettings
                    )
                }
            }
        }
    }

    /** True if the user has switched SpendBar on under Notification access. */
    private fun isNotificationAccessGranted(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver, "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(packageName)
    }

    private fun openNotificationAccessSettings() {
        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }
}

@Composable
fun SetupScreen(isGranted: () -> Boolean, onGrantClick: () -> Unit) {
    // Checked once when the screen first appears. After you flip the switch in
    // Settings and come back, fully close and reopen the app to see it update.
    val granted by remember { mutableStateOf(isGranted()) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("SpendBar — Phase 1", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(
            if (granted)
                "✅ Notification access is ON.\nMake a small UPI payment and watch Logcat (filter: SpendBar)."
            else
                "⚠️ SpendBar needs notification access to see your payments.\nTap below, find SpendBar in the list, and turn it on."
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onGrantClick) {
            Text(if (granted) "Open notification settings" else "Grant notification access")
        }
    }
}
