package app.tiffin.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import java.io.File

/** Legacy "com.android.launcher.action.INSTALL_SHORTCUT" broadcast. */
class InstallShortcutReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        try {
            val target = intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT, Intent::class.java) ?: return
            val name = intent.getStringExtra(Intent.EXTRA_SHORTCUT_NAME) ?: "Shortcut"
            val store = Store.get(ctx)
            val uri = target.toUri(0)
            if (store.items.any { it.type == "legacy" && it.uri == uri }) return
            val item = Item(store.nextId(), "legacy", "home", 0, 0).apply { label = name; this.uri = uri }
            val bmp = intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON, Bitmap::class.java)
            if (bmp != null) {
                val f = File(ctx.filesDir, "sc_${item.id}.png")
                f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                item.icon = f.name
            }
            store.addShortcutItem(item)
        } catch (_: Exception) {
        }
    }
}
