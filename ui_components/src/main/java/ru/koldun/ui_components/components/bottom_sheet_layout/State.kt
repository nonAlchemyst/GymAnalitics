package ru.koldun.ui_components.components.bottom_sheet_layout

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.roundToInt

class BottomSheetState(
    private val scope: CoroutineScope,
    private val animationSpec: AnimationSpec<Float>,
    private val state: BottomSheetStateHolder,
    private val offset: MutableIntState
) {
    private var minOffset: Int = 0
    private var maxOffset: Int = 0
    private val initialized: AtomicBoolean = AtomicBoolean(false)
    private var animationJob: Job? = null
    private val inRun: AtomicBoolean = AtomicBoolean(false)

    init {
        offset.intValue = maxOffset
    }

    fun onDrag(dragAmount: Int) {
        inRun.compareAndSet(false, true)
        offset.intValue = (offset.intValue + dragAmount).coerceIn(minOffset, maxOffset)
    }

    fun onDragEnd() {
        val currentOffset = offset.intValue

        if (abs(currentOffset - maxOffset) > abs(currentOffset - minOffset)) {
            animateUp()
        } else {
            animateDown()
        }
    }

    fun setNewOffsetLimits(newMaxOffset: Int, newMinOffset: Int) {
        maxOffset = newMaxOffset
        minOffset = newMinOffset

        if (initialized.getAndSet(true)) {
            offset.intValue = when (state.state.value) {
                BottomSheetLayoutState.Low -> {
                    maxOffset
                }
                BottomSheetLayoutState.High -> {
                    minOffset
                }
            }
        } else {
            offset.intValue = maxOffset
        }
    }

    fun animateTo(state: BottomSheetLayoutState) {
        when (state) {
            BottomSheetLayoutState.Low -> {
                animateDown()
            }
            BottomSheetLayoutState.High -> {
                animateUp()
            }
        }
    }

    fun inRun(): Boolean = inRun.get()

    fun isInitialized(): Boolean = initialized.get()

    private fun animateUp() {
        scope.launch {
            animationJob?.join()
            inRun.compareAndSet(false, true)
            animationJob = launch {
                Animatable(
                    initialValue = offset.intValue.toFloat()
                ).apply {
                    val result = animateTo(
                        targetValue = minOffset.toFloat(),
                        animationSpec = animationSpec
                    ) {
                        offset.intValue = this.value.roundToInt()
                    }

                    if (result.endReason == AnimationEndReason.Finished) {
                        state.changeState(BottomSheetLayoutState.High)
                        inRun.compareAndSet(true, false)
                    }
                }
            }
        }
    }

    private fun animateDown() {
        scope.launch {
            animationJob?.join()
            inRun.compareAndSet(false, true)
            animationJob = launch {
                Animatable(
                    initialValue = offset.intValue.toFloat()
                ).apply {
                    val result = animateTo(
                        targetValue = maxOffset.toFloat(),
                        animationSpec = animationSpec
                    ) {
                        offset.intValue = this.value.roundToInt()
                    }

                    if (result.endReason == AnimationEndReason.Finished) {
                        state.changeState(BottomSheetLayoutState.Low)
                        inRun.compareAndSet(true, false)
                    }
                }
            }
        }
    }
}

class BottomSheetStateHolder(
    initState: BottomSheetLayoutState
) {
    private val internalState: MutableState<BottomSheetLayoutState> = mutableStateOf(initState)
    val state: State<BottomSheetLayoutState> = internalState

    internal fun changeState(newState: BottomSheetLayoutState) {
        internalState.value = newState
    }
}

enum class BottomSheetLayoutState {
    Low, High
}