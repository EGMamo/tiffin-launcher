package app.tiffin.launcher

import android.app.Activity
import android.content.Intent

/**
 * Swipe right opens Discover in the Google app (its Home tab is the Discover feed); Back returns to the launcher.
 * Google's launcher-overlay service only answers launchers it has whitelisted, so it never shows the feed here;
 * going through the Google app is the path that works every time.
 */
class GoogleFeed(private val act: Activity) {
    companion object {
        const val GSA = "com.google.android.googlequicksearchbox"
    }

    /** Starts the Google app on a fresh task rooted at its Home tab, so Back always lands on the launcher. */
    fun openDiscoverApp(): Boolean {
        val i = act.packageManager.getLaunchIntentForPackage(GSA) ?: return false
        return try {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            act.startActivity(i, android.app.ActivityOptions.makeCustomAnimation(act, android.R.anim.fade_in, android.R.anim.fade_out).toBundle())
            true
        } catch (_: Exception) { false }
    }
}
