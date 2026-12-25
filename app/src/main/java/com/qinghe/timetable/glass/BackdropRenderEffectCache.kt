package com.qinghe.timetable.glass

import androidx.compose.ui.graphics.RenderEffect
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.effect

/** Per-scope cache for parameterized lens effects (BiliPai's BackdropRenderEffectCache). */
class BackdropRenderEffectCache(parameterCount: Int) {
    private val parameters = FloatArray(parameterCount) { Float.NaN }
    private var changed = true
    private var lensEffect: RenderEffect? = null
    private var chainInput: RenderEffect? = null
    private var chainResult: RenderEffect? = null

    val needsUpdate: Boolean get() = changed || lensEffect == null

    operator fun set(index: Int, value: Float) {
        if (parameters[index] != value) {
            parameters[index] = value
            changed = true
        }
    }

    fun store(effect: RenderEffect?) {
        lensEffect = effect
        changed = false
        chainInput = null
        chainResult = null
    }

    fun applyTo(scope: BackdropEffectScope) {
        val lens = lensEffect ?: return
        val input = scope.renderEffect
        if (chainResult == null || chainInput !== input) {
            scope.effect(lens)
            chainInput = input
            chainResult = scope.renderEffect
        } else {
            scope.renderEffect = chainResult
        }
    }
}
