package com.spendbar.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * The "ears" of SpendBar.
 *
 * Android calls onNotificationPosted() every time ANY app shows a notification.
 * We filter down to the payment apps we care about, pull the text out, and try
 * to read a rupee amount from it. For Phase 1 we just log the result so you can
 * confirm it works in Logcat. Storing + the live chip come in later phases.
 */
class PaymentNotificationListener : NotificationListenerService() {

    // Android package names of the apps we listen to.
    // (These are the app's real IDs, not their display names.)
    private val watchedApps = setOf(
        "com.google.android.apps.nbu.paisa.user", // Google Pay
        "com.phonepe.app",                        // PhonePe
        "net.one97.paytm"                         // Paytm
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Ignore everything that isn't one of our payment apps.
        if (sbn.packageName !in watchedApps) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        val text = "$title $body"

        val spend = AmountParser.parse(text)
        if (spend != null) {
            Log.d(TAG, "SPEND  ₹${spend.amount}  from ${sbn.packageName}  |  $text")
        } else {
            // Logged too, so you can see what got skipped and fix the parser if needed.
            Log.d(TAG, "skip   from ${sbn.packageName}  |  $text")
        }
    }

    companion object {
        // Filter Logcat by this tag to watch SpendBar only.
        private const val TAG = "SpendBar"
    }
}
