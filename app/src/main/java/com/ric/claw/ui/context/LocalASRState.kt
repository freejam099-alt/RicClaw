package com.ric.claw.ui.context

import androidx.compose.runtime.compositionLocalOf
import com.ric.claw.ui.hooks.CustomAsrState

val LocalASRState = compositionLocalOf<CustomAsrState> { error("Not provided yet") }

