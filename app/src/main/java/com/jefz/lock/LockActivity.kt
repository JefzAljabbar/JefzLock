package com.jefz.lock

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

/** Pintasan tanpa tampilan: dipanggil dari gestur Nova Launcher untuk langsung mengunci. */
class LockActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (!Settings.canDrawOverlays(this)) Toast.makeText(this, "Buka JefzLock dan izinkan overlay dulu", Toast.LENGTH_LONG).show()
        else if (!Prefs.hasPattern(this)) Toast.makeText(this, "Buka JefzLock dan atur pola dulu", Toast.LENGTH_LONG).show()
        else startForegroundService(Intent(this, LockService::class.java).setAction("LOCK"))
        finish()
    }
}
