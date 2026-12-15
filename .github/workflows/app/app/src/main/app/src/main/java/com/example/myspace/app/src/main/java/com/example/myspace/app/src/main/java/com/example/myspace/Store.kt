package com.example.myspace

import android.content.Context

data class Clone(val pkg: String, val userId: Int)

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("space", Context.MODE_PRIVATE)

    fun clones(): List<Clone> =
        sp.getStringSet("clones", emptySet())!!.mapNotNull {
            val (p, u) = it.split("|").takeIf { s -> s.size == 2 } ?: return@mapNotNull null
            Clone(p, u.toInt())
        }.sortedBy { it.pkg }

    fun add(c: Clone) = save(clones() + c)
    fun remove(c: Clone) = save(clones() - c)
    fun nextUserId(pkg: String) = (clones().filter { it.pkg == pkg }.maxOfOrNull { it.userId } ?: -1) + 1

    private fun save(l: List<Clone>) =
        sp.edit().putStringSet("clones", l.map { "${it.pkg}|${it.userId}" }.toSet()).apply()

    var pin: String?
        get() = sp.getString("pin", null)
        set(v) = sp.edit().putString("pin", v).apply()
}
