package com.lagradost.cloudstream3

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.lagradost.api.ctx
import com.lagradost.cloudstream3.utils.DataStore.getKey
import com.lagradost.cloudstream3.utils.DataStore.getKeys
import com.lagradost.cloudstream3.utils.DataStore.removeKey
import com.lagradost.cloudstream3.utils.DataStore.removeKeys
import com.lagradost.cloudstream3.utils.DataStore.setKey
import java.lang.ref.WeakReference

/**
 * Runtime compatibility bridge for `com.lagradost.cloudstream3.CloudStreamApp`.
 *
 * `library-android:v4.8.0` omits the CloudStream app class itself, so extensions like
 * 4K HDHUB, HDHub4u, VegaMovies, etc. fail with:
 * `Failed resolution of: Lcom/lagradost/cloudstream3/CloudStreamApp;`
 *
 * Providing this exact package/class + companion signatures (initialized by `ScoldApp`)
 * makes those `.cs3` extensions resolve context, cached keys, and browser intents natively.
 */
class CloudStreamApp {
    companion object {
        private var _context: WeakReference<Context>? = null

        var context: Context?
            get() = _context?.get()
            set(value) {
                _context = value?.let { WeakReference(it) }
                runCatching {
                    ctx = value?.let { WeakReference(it) }
                }
            }

        fun setAppContext(appContext: Context) {
            context = appContext.applicationContext ?: appContext
        }

        tailrec fun Context.getActivity(): Activity? = when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.getActivity()
            else -> null
        }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? =
            context?.getKey(path, valueType)

        fun <T : Any> setKeyClass(path: String, value: T) {
            context?.setKey(path, value)
        }

        fun removeKeys(folder: String): Int? =
            context?.removeKeys(folder)

        fun <T> setKey(path: String, value: T) {
            context?.setKey(path, value)
        }

        fun <T> setKey(folder: String, path: String, value: T) {
            context?.setKey(folder, path, value)
        }

        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? =
            context?.getKey(path, defVal)

        inline fun <reified T : Any> getKey(path: String): T? =
            context?.getKey(path)

        inline fun <reified T : Any> getKey(folder: String, path: String): T? =
            context?.getKey(folder, path)

        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? =
            context?.getKey(folder, path, defVal)

        fun getKeys(folder: String): List<String>? =
            context?.getKeys(folder)

        fun removeKey(folder: String, path: String) {
            context?.removeKey(folder, path)
        }

        fun removeKey(path: String) {
            context?.removeKey(path)
        }

        fun openBrowser(url: String, fallbackWebView: Boolean = false, fragment: Any? = null) {
            val c = context ?: return
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                c.startActivity(intent)
            }.onFailure {
                Log.w("ScoldCloudStreamApp", "openBrowser failed for $url", it)
            }
        }

        fun openBrowser(url: String, activity: Activity?) {
            openBrowser(url, false, null)
        }
    }
}
