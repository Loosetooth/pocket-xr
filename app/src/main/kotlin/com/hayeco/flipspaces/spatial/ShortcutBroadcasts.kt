package com.hayeco.flipspaces.spatial

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.hayeco.flipspaces.Log
import com.hayeco.flipspaces.core.spatial.KeyShortcut

/**
 * Unreleased (global shortcuts from a key remapper such as Key Mapper, whichever app has the keys): another app runs a
 * Space shortcut with a broadcast, "com.hayeco.flipspaces.action.RECENTER" and so on ([KeyShortcut.action]). The
 * Ctrl+Alt keys reach the Space only while its own window has the keys; a remapper's "Send intent" works whichever app
 * has them.
 *
 * Registered while the process lives (FlipSpacesApp), not in the manifest: Android does not deliver a broadcast sent
 * without a package to a manifest receiver, and remappers send them that way. A broadcast while the Space is not up is
 * logged and dropped, rather than kept for the next Space or opening one.
 *
 * Exported with no permission on purpose: any app may send these. They only do what the shortcuts do (recenter,
 * arrange, open Apps, switch or close a window), and the extras are not read.
 */
object ShortcutBroadcasts {
    private const val TAG = "FlipSpaces/Mode"

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val shortcut = KeyShortcut.forAction(intent.action) ?: return
            if (!SpaceSession.active) {
                Log.i(TAG, "shortcut broadcast ${intent.action} ignored: the Space is not open")
                return
            }
            Log.i(TAG, "shortcut broadcast ${intent.action}: ${shortcut.label}")
            SpaceSession.shortcut(shortcut)
        }
    }

    fun register(context: Context) {
        val filter = IntentFilter().apply { KeyShortcut.entries.forEach { addAction(it.action) } }
        runCatching {
            ContextCompat.registerReceiver(context.applicationContext, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        }.onFailure { Log.w(TAG, "shortcut broadcasts: ${it.message}") }
    }
}
