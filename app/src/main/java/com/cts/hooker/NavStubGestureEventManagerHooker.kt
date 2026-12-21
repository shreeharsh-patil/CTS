package com.cts.hooker

import android.content.Context
import com.cts.config.XposedConfig.CONFIG_NAME
import com.cts.config.XposedConfig.DEFAULT_CONFIG
import com.cts.config.XposedConfig.KEY_GESTURE_TRIGGER
import com.cts.config.XposedConfig.KEY_VIBRATE
import com.cts.module
import com.cts.ui.activity.triggerCircleToSearch
import io.github.libxposed.api.XposedInterface.Chain
import io.github.libxposed.api.XposedInterface.Hooker
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import java.lang.reflect.Method

class NavStubGestureEventManagerHooker {
    companion object {
        private var getInstance: Method? = null

        fun hook(param: PackageReadyParam) {
            val navStubGestureEventManager = param.classLoader.loadClass("com.miui.home.recents.gesture.NavStubGestureEventManager")
            getInstance = runCatching {
                param.classLoader.loadClass("com.miui.home.launcher.Application").getDeclaredMethod("getInstance")
            }.getOrNull()
            module!!.hook(navStubGestureEventManager.getDeclaredMethod("handleLongPressEvent")).intercept(HandleLongPressEventHooker())
        }
        
        class HandleLongPressEventHooker : Hooker {
            override fun intercept(chain: Chain): Any? {
                val prefs = module!!.getRemotePreferences(CONFIG_NAME)
                if (prefs.getBoolean(KEY_GESTURE_TRIGGER, DEFAULT_CONFIG[KEY_GESTURE_TRIGGER] as Boolean)) {
                    triggerCircleToSearch(
                        1,
                        getInstance?.invoke(null) as? Context,
                        prefs.getBoolean(
                            KEY_VIBRATE,
                            DEFAULT_CONFIG[KEY_VIBRATE] as Boolean
                        )
                    )
                    return null
                }
                return chain.proceed()
            }
        }
    }
}