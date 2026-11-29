package com.jefz.lock

import android.content.Context
import java.security.MessageDigest

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("jl", Context.MODE_PRIVATE)
    private fun hash(seq: List<Int>): String =
        MessageDigest.getInstance("SHA-256").digest(("jefz" + seq.joinToString("")).toByteArray())
            .joinToString("") { "%02x".format(it) }
    fun setPattern(c: Context, seq: List<Int>) { p(c).edit().putString("h", hash(seq)).apply() }
    fun hasPattern(c: Context) = p(c).getString("h", null) != null
    fun check(c: Context, seq: List<Int>) = hash(seq) == p(c).getString("h", null)
}
