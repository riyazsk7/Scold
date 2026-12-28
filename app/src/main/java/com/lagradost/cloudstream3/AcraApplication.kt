package com.lagradost.cloudstream3

import android.app.Activity
import android.content.Context

/**
 * Legacy compatibility alias for older `.cs3` extensions that still reference
 * `com.lagradost.cloudstream3.AcraApplication` instead of `CloudStreamApp`.
 */
class AcraApplication {
    companion object {
        var context: Context?
            get() = CloudStreamApp.context
            set(value) {
                CloudStreamApp.context = value
            }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? =
            CloudStreamApp.getKeyClass(path, valueType)

        fun <T : Any> setKeyClass(path: String, value: T) =
            CloudStreamApp.setKeyClass(path, value)

        fun removeKeys(folder: String): Int? = CloudStreamApp.removeKeys(folder)

        fun <T> setKey(path: String, value: T) = CloudStreamApp.setKey(path, value)

        fun <T> setKey(folder: String, path: String, value: T) =
            CloudStreamApp.setKey(folder, path, value)

        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? =
            CloudStreamApp.getKey(path, defVal)

        inline fun <reified T : Any> getKey(path: String): T? =
            CloudStreamApp.getKey(path)

        inline fun <reified T : Any> getKey(folder: String, path: String): T? =
            CloudStreamApp.getKey(folder, path)

        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? =
            CloudStreamApp.getKey(folder, path, defVal)

        fun getKeys(folder: String): List<String>? = CloudStreamApp.getKeys(folder)

        fun removeKey(folder: String, path: String) = CloudStreamApp.removeKey(folder, path)

        fun removeKey(path: String) = CloudStreamApp.removeKey(path)

        fun openBrowser(url: String, activity: Activity?) =
            CloudStreamApp.openBrowser(url, activity)
    }
}
