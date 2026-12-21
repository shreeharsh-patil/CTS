package com.cts

import android.Manifest
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log
import androidx.core.content.edit
import com.cts.config.AppConfig.CONFIG_NAME
import com.cts.config.AppConfig.DEFAULT_CONFIG
import com.cts.config.AppConfig.KEY_ASSIST_GESTURE
import com.cts.config.AppConfig.KEY_PREVIOUS_ASSISTANT
import com.cts.ui.activity.LOG_TAG
import com.cts.ui.activity.MainActivity

/**
 * Makes the system assistant gesture (long press home/power, corner swipe) open CTS.
 *
 * The system keeps two settings: "assistant" is what the gesture opens, and
 * "voice_interaction_service" is the service that shows Circle to Search. Selecting CTS as the
 * default assistant app would clear the second one and break the trigger, so only the first one is
 * changed here and Google stays the default assistant app.
 */
object AssistGesture {
    // Settings.Secure.ASSISTANT and Settings.Secure.VOICE_INTERACTION_SERVICE, both hidden
    private const val ASSISTANT = "assistant"
    private const val VOICE_INTERACTION_SERVICE = "voice_interaction_service"
    private const val JOB_ID = 1

    fun hasPermission(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ASSIST_GESTURE, DEFAULT_CONFIG[KEY_ASSIST_GESTURE] as Boolean) && hasPermission(context)

    fun setEnabled(context: Context, enabled: Boolean): Boolean {
        val success = if (enabled) apply(context) else restore(context)
        if (success) {
            prefs(context).edit { putBoolean(KEY_ASSIST_GESTURE, enabled) }
            if (enabled) watch(context) else context.getSystemService(JobScheduler::class.java).cancel(JOB_ID)
        }
        return success
    }

    /**
     * The system resets the setting to the default assistant app on every boot, so redirect it again.
     * If the user has selected another default assistant app since then, respect that and turn off.
     */
    fun reapply(context: Context): Boolean {
        if (!isEnabled(context)) return false
        val current = runCatching { Settings.Secure.getString(context.contentResolver, ASSISTANT) }.getOrNull()
        val previous = prefs(context).getString(KEY_PREVIOUS_ASSISTANT, null)
        if (!isSelf(context, current) && !current.isNullOrEmpty() && packageOf(current) != packageOf(previous)) {
            prefs(context).edit { putBoolean(KEY_ASSIST_GESTURE, false) }
            return false
        }
        apply(context)
        watch(context)
        return true
    }

    /** Runs [AssistGestureJob] once when the setting changes, even if CTS is not running. */
    private fun watch(context: Context) {
        val trigger = JobInfo.TriggerContentUri(Settings.Secure.getUriFor(ASSISTANT), 0)
        context.getSystemService(JobScheduler::class.java).schedule(
            JobInfo.Builder(JOB_ID, ComponentName(context, AssistGestureJob::class.java))
                .addTriggerContentUri(trigger)
                .setTriggerContentUpdateDelay(500)
                .setTriggerContentMaxDelay(2000)
                .build()
        )
    }

    private fun apply(context: Context): Boolean = runCatching {
        val resolver = context.contentResolver
        val current = Settings.Secure.getString(resolver, ASSISTANT)
        if (isSelf(context, current)) return@runCatching true
        prefs(context).edit { putString(KEY_PREVIOUS_ASSISTANT, current) }
        Settings.Secure.putString(resolver, ASSISTANT, self(context).flattenToShortString())
    }.onFailure { e ->
        Log.e(LOG_TAG, "redirect assist gesture failed", e)
    }.getOrDefault(false)

    private fun restore(context: Context): Boolean = runCatching {
        val resolver = context.contentResolver
        // Already changed by the system or the user, nothing to restore
        if (!isSelf(context, Settings.Secure.getString(resolver, ASSISTANT))) return@runCatching true
        val previous = prefs(context).getString(KEY_PREVIOUS_ASSISTANT, null)?.takeIf { it.isNotEmpty() }
            ?: Settings.Secure.getString(resolver, VOICE_INTERACTION_SERVICE)
        Settings.Secure.putString(resolver, ASSISTANT, previous)
    }.onFailure { e ->
        Log.e(LOG_TAG, "restore assist gesture failed", e)
    }.getOrDefault(false)

    private fun self(context: Context) = ComponentName(context, MainActivity::class.java)

    private fun isSelf(context: Context, component: String?) =
        component != null && ComponentName.unflattenFromString(component) == self(context)

    private fun packageOf(component: String?) = component?.substringBefore('/')

    private fun prefs(context: Context) = context.getSharedPreferences(CONFIG_NAME, Context.MODE_PRIVATE)
}

class AssistGestureReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> AssistGesture.reapply(context)
        }
    }
}

class AssistGestureJob : JobService() {
    // Scheduling the same job again from here also finishes this one
    override fun onStartJob(params: JobParameters): Boolean = AssistGesture.reapply(this)

    override fun onStopJob(params: JobParameters): Boolean = false
}
