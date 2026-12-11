package ru.koldun.ui_components.components.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private class ShakeNode(
    private var enabled: Boolean,
    private var amplitude: Float,
    private var onAnimationFinish: () -> Unit
) : Modifier.Node(), LayoutModifierNode {

    private val offset = Animatable(0f)
    private var animationJob: Job? = null

    override fun onAttach() {
        if (enabled) startShake()
    }

    fun update(enabled: Boolean, amplitude: Float, onAnimationFinish: () -> Unit) {
        val shouldStart = enabled && !this.enabled
        this.enabled = enabled
        this.amplitude = amplitude
        this.onAnimationFinish = onAnimationFinish
        if (shouldStart) startShake()
    }

    private fun startShake() {
        animationJob?.cancel()
        animationJob = coroutineScope.launch {
            offset.snapTo(0f)
            repeat(3) {
                offset.animateTo(amplitude, tween(25, easing = FastOutLinearInEasing))
                offset.animateTo(-amplitude, tween(25, easing = FastOutLinearInEasing))
            }
            offset.animateTo(0f, tween(50, easing = LinearEasing))
            onAnimationFinish()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.place(offset.value.roundToInt(), 0)
        }
    }
}

private data class ShakeElement(
    val enabled: Boolean,
    val amplitude: Float,
    val onAnimationFinish: () -> Unit
) : ModifierNodeElement<ShakeNode>() {

    override fun create() = ShakeNode(enabled, amplitude, onAnimationFinish)

    override fun update(node: ShakeNode) {
        node.update(enabled, amplitude, onAnimationFinish)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ShakeElement) return false

        return enabled == other.enabled &&
                amplitude == other.amplitude &&
                onAnimationFinish == other.onAnimationFinish
    }

    override fun hashCode(): Int {
        var result = enabled.hashCode()
        result = 31 * result + amplitude.hashCode()
        result = 31 * result + onAnimationFinish.hashCode()
        return result
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shake"
        properties["enabled"] = enabled
        properties["amplitude"] = amplitude
    }
}

fun Modifier.shake(
    enabled: Boolean,
    amplitude: Float = 15f,
    onAnimationFinish: () -> Unit = {}
): Modifier = this then ShakeElement(enabled, amplitude, onAnimationFinish)