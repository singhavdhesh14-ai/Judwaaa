package com.example.myspace

import android.content.Context

object Engine {
    var ready = false; private set

    fun attach(base: Context) {
    }

    fun create() {
    }

    fun install(pkg: String, userId: Int): Boolean {
        if (!ready) return false
        return false
    }

    fun launch(pkg: String, userId: Int): Boolean {
        if (!ready) return false
        return false
    }

    fun remove(pkg: String, userId: Int) {
    }
}
