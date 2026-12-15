package com.example.myspace

import android.app.Application
import android.content.Context

class MyApp : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        Engine.attach(base)
    }
    override fun onCreate() {
        super.onCreate()
        Engine.create()
    }
}
