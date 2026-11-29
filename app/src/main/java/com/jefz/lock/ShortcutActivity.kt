package com.jefz.lock

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/** Dipanggil Nova Launcher (menu Pintasan / Shortcuts) untuk membuat pintasan "Kunci JefzLock". */
class ShortcutActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val launch = Intent(this, LockActivity::class.java).setAction(Intent.ACTION_MAIN)
        val result = Intent()
            .putExtra(Intent.EXTRA_SHORTCUT_INTENT, launch)
            .putExtra(Intent.EXTRA_SHORTCUT_NAME, getString(R.string.lock_label))
            .putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource.fromContext(this, R.drawable.ic_shortcut))
        setResult(RESULT_OK, result)
        finish()
    }
}
