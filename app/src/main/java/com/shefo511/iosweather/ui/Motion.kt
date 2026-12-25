package com.shefo511.iosweather.ui

import android.app.Dialog
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator

object Motion {
    val smooth = PathInterpolator(.2f, .9f, .1f, 1f)

    fun rise(v: View, order: Int, distance: Float = 36f) {
        v.alpha = 0f
        v.translationY = distance * v.resources.displayMetrics.density
        v.scaleX = .96f
        v.scaleY = .96f
        v.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setStartDelay(45L * minOf(order, 12)).setDuration(520).setInterpolator(smooth).start()
    }

    fun stagger(group: ViewGroup) {
        for (i in 0 until group.childCount) rise(group.getChildAt(i), i)
    }

    fun spring(v: View) {
        v.animate().scaleX(1f).scaleY(1f).alpha(1f).setStartDelay(0).setDuration(320)
            .setInterpolator(OvershootInterpolator(3f)).start()
    }

    /** Real blur of whatever is behind a sheet, where the phone supports it. */
    fun blurBehind(dialog: Dialog) {
        if (Build.VERSION.SDK_INT < 31) return
        dialog.window?.apply {
            addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            attributes = attributes.apply { blurBehindRadius = 60 }
        }
    }
}
