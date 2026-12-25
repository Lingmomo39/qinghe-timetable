package com.qinghe.timetable.glass

import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.colorControls

/** BiliPai's vibrancy: saturation 1.5×. */
fun BackdropEffectScope.vibrancy(saturation: Float = 1.5f) {
    colorControls(brightness = 0f, contrast = 1f, saturation = saturation.coerceIn(0f, 2f))
}
