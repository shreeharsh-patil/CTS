package com.cts.hooker

import android.content.Context
import com.cts.config.XposedConfig.CONFIG_NAME
import com.cts.config.XposedConfig.DEFAULT_CONFIG
import com.cts.config.XposedConfig.KEY_GESTURE_TRIGGER
import com.cts.config.XposedConfig.KEY_VIBRATE
import com.cts.module
import com.cts.ui.activity.triggerCircleToSearch
import io.github.libxposed.api.XposedInterface.Hooker
import io.github.libxposed.api.XposedInterface.Chain

class InvokeOmniHooker : Hooker {
    override fun intercept(chain: Chain): Any? {
        val prefs = module!!.getRemotePreferences(CONFIG_NAME)
        return if (prefs.getBoolean(KEY_GESTURE_TRIGGER, DEFAULT_CONFIG[KEY_GESTURE_TRIGGER] as Boolean)) {
            triggerCircleToSearch(
                chain.args[2] as Int,
                chain.args[0] as Context?,
                prefs.getBoolean(KEY_VIBRATE, DEFAULT_CONFIG[KEY_VIBRATE] as Boolean)
            )
        } else {
            chain.proceed()
        }
    }
}