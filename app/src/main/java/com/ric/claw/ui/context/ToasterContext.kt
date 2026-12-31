package com.ric.claw.ui.context

import androidx.compose.runtime.staticCompositionLocalOf
import com.ric.claw.lib.ui.toast.ToasterState

val LocalToaster = staticCompositionLocalOf<ToasterState> { error("Not provided") }