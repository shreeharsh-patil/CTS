package com.cts

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** The launcher icon is hidden by default, see the Launcher alias in AndroidManifest.xml. */
object LauncherIcon {
    fun isVisible(context: Context): Boolean =
        context.packageManager.getComponentEnabledSetting(alias(context)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED

    fun setVisible(context: Context, visible: Boolean) {
        context.packageManager.setComponentEnabledSetting(
            alias(context),
            if (visible) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            PackageManager.DONT_KILL_APP
        )
    }

    private fun alias(context: Context) = ComponentName(context, "com.cts.Launcher")
}
