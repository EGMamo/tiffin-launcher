package app.tiffin.launcher

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent

/**
 * Turns the screen off like the power button (so fingerprint unlock still works).
 * It listens to no events and reads nothing from the screen.
 */
class SleepService : AccessibilityService() {
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onUnbind(intent: android.content.Intent?): Boolean { if (instance === this) instance = null; return super.onUnbind(intent) }
    override fun onDestroy() { if (instance === this) instance = null; super.onDestroy() }

    companion object {
        @Volatile var instance: SleepService? = null

        /** False in the sideload build, whose manifest leaves this service out. */
        fun included(ctx: Context) = try {
            ctx.packageManager.getServiceInfo(ComponentName(ctx, SleepService::class.java), PackageManager.ComponentInfoFlags.of(0))
            true
        } catch (_: PackageManager.NameNotFoundException) { false }
    }
}
