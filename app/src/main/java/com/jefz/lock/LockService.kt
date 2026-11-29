package com.jefz.lock

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.os.PowerManager
import android.view.WindowManager

class LockService : Service() {
    private var wl: PowerManager.WakeLock? = null
    private var view: PatternView? = null
    private var params: WindowManager.LayoutParams? = null
    private var bright = false

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        startFg()
        if (wl == null) {
            wl = (getSystemService(Context.POWER_SERVICE) as PowerManager)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "jefz:lock").apply { acquire() }
        }
        if (i?.action == "LOCK") showOverlay()
        return START_STICKY
    }

    @Suppress("DEPRECATION")
    private fun startFg() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("lock", "JefzLock", NotificationManager.IMPORTANCE_LOW))
        val pi = PendingIntent.getService(this, 0, Intent(this, LockService::class.java).setAction("LOCK"),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = Notification.Builder(this, "lock")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("JefzLock aktif")
            .setContentText("HP dijaga tetap menyala")
            .addAction(Notification.Action.Builder(0, "Kunci sekarang", pi).build())
            .build()
        startForeground(1, n)
    }

    private fun showOverlay() {
        if (view != null || !Prefs.hasPattern(this)) return
        val v = PatternView(this)
        v.onDone = { seq -> if (seq.size >= 4 && Prefs.check(this, seq)) hideOverlay() else v.hint = "Pola salah" }
        val flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, flags, PixelFormat.OPAQUE)
        lp.screenBrightness = 0.01f
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        // Ketuk dua kali: balik warna + kecerahan maksimum (untuk di bawah matahari), ketuk dua kali lagi untuk kembali redup.
        bright = false
        v.onDoubleTap = {
            bright = !bright
            v.inverted = bright
            lp.screenBrightness = if (bright) 1.0f else 0.01f
            try { wm.updateViewLayout(v, lp) } catch (_: Exception) {}
        }
        wm.addView(v, lp)
        view = v
        params = lp
    }

    private fun hideOverlay() {
        view?.let { try { (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(it) } catch (_: Exception) {} }
        view = null; params = null; bright = false
    }

    override fun onDestroy() {
        hideOverlay(); wl?.release(); wl = null
        super.onDestroy()
    }
}
