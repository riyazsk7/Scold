package com.lagradost.cloudstream3.plugins

import android.content.Context
import android.content.res.Resources
import android.util.Log

/**
 * Compatibility base class for CloudStream extensions that subclass
 * `com.lagradost.cloudstream3.plugins.Plugin` instead of `BasePlugin`.
 */
abstract class Plugin : BasePlugin() {
    @Throws(Throwable::class)
    open fun load(context: Context) {
        load()
    }

    var resources: Resources? = null

    var openSettings: ((context: Context) -> Unit)? = null

    fun logScold(message: String) {
        Log.i("ScoldPlugin", message)
    }
}
