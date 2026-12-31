package com.ric.claw.ui.context

import androidx.compose.runtime.compositionLocalOf
import com.ric.claw.ui.hooks.CustomTtsState

val LocalTTSState = compositionLocalOf<CustomTtsState> { error("Not provided yet") }
