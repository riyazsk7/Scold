package com.lagradost.cloudstream3

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.lang.ref.WeakReference

/**
 * Compatibility implementation of CloudStream's `CommonActivity` for `.cs3` extensions
 * that read `CommonActivity.activity` or trigger `CommonActivity.showToast(...)`.
 */
object CommonActivity {
    private var _activity: WeakReference<Activity>? = null

    var activity: Activity?
        get() = _activity?.get()
        private set(value) {
            _activity = value?.let { WeakReference(it) }
        }

    fun setActivityInstance(newActivity: Activity?) {
        activity = newActivity
    }

    fun showToast(message: String?, duration: Int = Toast.LENGTH_SHORT) {
        if (message.isNullOrBlank()) return
        val ctx = activity ?: CloudStreamApp.context ?: return
        val show = {
            runCatching { Toast.makeText(ctx, message, duration).show() }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            show()
        } else {
            Handler(Looper.getMainLooper()).post { show() }
        }
    }

    fun showToast(activity: Activity?, message: String?, duration: Int = Toast.LENGTH_SHORT) {
        if (message.isNullOrBlank()) return
        val ctx = activity ?: CommonActivity.activity ?: CloudStreamApp.context ?: return
        val show = {
            runCatching { Toast.makeText(ctx, message, duration).show() }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            show()
        } else {
            Handler(Looper.getMainLooper()).post { show() }
        }
    }

    fun showToast(message: Int, duration: Int = Toast.LENGTH_SHORT) {
        val ctx = activity ?: CloudStreamApp.context ?: return
        val str = runCatching { ctx.getString(message) }.getOrNull() ?: return
        showToast(str, duration)
    }

    fun showToast(activity: Activity?, message: Int, duration: Int = Toast.LENGTH_SHORT) {
        val ctx = activity ?: CommonActivity.activity ?: CloudStreamApp.context ?: return
        val str = runCatching { ctx.getString(message) }.getOrNull() ?: return
        showToast(activity, str, duration)
    }

    val screenWidth: Int
        get() = (activity?.resources ?: CloudStreamApp.context?.resources)
            ?.displayMetrics?.widthPixels ?: 1080

    val screenHeight: Int
        get() = (activity?.resources ?: CloudStreamApp.context?.resources)
            ?.displayMetrics?.heightPixels ?: 2400
}
