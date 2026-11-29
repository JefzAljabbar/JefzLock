package com.jefz.lock

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad * 2, pad, pad) }
        fun btn(t: String, a: () -> Unit) { root.addView(Button(this).apply { text = t; setOnClickListener { a() } }) }

        root.addView(TextView(this).apply {
            textSize = 14f
            text = "JefzLock\n\nSet kunci layar bawaan Android ke \"Tidak ada\" atau \"Geser\". " +
                "Layar akan tetap menyala (hitam redup) dan dibuka dengan pola JefzLock."
        })
        btn("1. Izinkan tampil di atas app lain") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        btn("2. Abaikan optimasi baterai (JefzLock)") {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
        }
        btn("3. Atur pola") { setupPattern() }
        btn("Mulai layanan") { start(null) }
        btn("Kunci sekarang") {
            if (!Settings.canDrawOverlays(this)) Toast.makeText(this, "Izinkan overlay dulu (langkah 1)", Toast.LENGTH_LONG).show()
            else if (!Prefs.hasPattern(this)) Toast.makeText(this, "Atur pola dulu (langkah 3)", Toast.LENGTH_LONG).show()
            else start("LOCK")
        }
        btn("Berhenti total") { stopService(Intent(this, LockService::class.java)) }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun start(action: String?) {
        startForegroundService(Intent(this, LockService::class.java).apply { if (action != null) setAction(action) })
    }

    private fun setupPattern() {
        var first: List<Int>? = null
        val v = PatternView(this)
        v.hint = "Gambar pola baru (min. 4 titik)"
        val d = AlertDialog.Builder(this).setView(v).setNegativeButton("Batal", null).create()
        v.onDone = { seq ->
            if (seq.size < 4) v.hint = "Minimal 4 titik"
            else if (first == null) { first = seq; v.hint = "Ulangi pola untuk konfirmasi" }
            else if (first == seq) { Prefs.setPattern(this, seq); Toast.makeText(this, "Pola tersimpan", Toast.LENGTH_SHORT).show(); d.dismiss() }
            else { first = null; v.hint = "Tidak sama, ulangi dari awal" }
        }
        d.show()
    }
}
