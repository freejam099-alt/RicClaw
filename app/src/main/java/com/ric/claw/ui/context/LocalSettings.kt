package com.ric.claw.ui.context

import androidx.compose.runtime.compositionLocalOf
import com.ric.claw.data.datastore.Settings

val LocalSettings = compositionLocalOf<Settings> {
    error("No SettingsStore provided")
}
