package com.cts

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import com.cts.ui.viewmodel.SettingsViewModel

class MainApplication : Application() {
    val settingsViewModel: SettingsViewModel by lazy {
        ViewModelProvider.AndroidViewModelFactory.getInstance(this)
            .create(SettingsViewModel::class.java)
    }
}