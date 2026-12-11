package ru.koldun.ui_components.components.bottom_sheet_layout

import androidx.annotation.IntRange
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.defaultTextStyle
import kotlin.math.roundToInt

@Composable
fun BottomSheetLayout(
    modifier: Modifier = Modifier,
    state: BottomSheetStateHolder,
    animationSpec: AnimationSpec<Float> = tween(),
    pinHeader: Boolean,
    @IntRange(0, 100) percentsFillScreen: Int = 100,
    header: (@Composable () -> Unit)? = null,
    content: @Composable BottomSheetLayoutAnimator.() -> Unit
) {
    val offsetState = remember { mutableIntStateOf(0) }
    val offset by offsetState

    val scope = rememberCoroutineScope()
    val sheetState = remember {
        BottomSheetState(
            scope = scope,
            animationSpec = animationSpec,
            state = state,
            offset = offsetState
        )
    }
    val animator = remember {
        object : BottomSheetLayoutAnimator {
            override fun animateTo(state: BottomSheetLayoutState) {
                sheetState.animateTo(state)
            }
        }
    }
    var headerContentHeight by remember {
        mutableStateOf(
            HeaderContentHeight(
                0,
                0,
                0,
                0,
                0
            )
        )
    }

    LaunchedEffect(headerContentHeight) {
        sheetState.setNewOffsetLimits(
            newMaxOffset = headerContentHeight.maxOffset,
            newMinOffset = headerContentHeight.minOffset
        )
    }

    LaunchedEffect(state.state.value) {
        sheetState.animateTo(state.state.value)
    }

    val contents = if (header != null) {
        mutableListOf<@Composable () -> Unit>(
            {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDrag = { _, dragAmount ->
                                    sheetState.onDrag(dragAmount.y.roundToInt())
                                },
                                onDragEnd = {
                                    sheetState.onDragEnd()
                                }
                            )
                        }
                ) {
                    header()
                }
            }
        )
    } else {
        mutableListOf<@Composable () -> Unit>()
    }.apply {
        add(
            {
                Box(
                    modifier = Modifier
                        .wrapContentSize()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDrag = { _, dragAmount ->
                                    sheetState.onDrag(dragAmount.y.roundToInt())
                                },
                                onDragEnd = {
                                    sheetState.onDragEnd()
                                }
                            )
                        }
                ) { content(animator) }
            }
        )
    }

    Layout(
        modifier = modifier,
        contents = contents
    ) { measurements, constraints ->
        val headerConstraints = constraints.copy(
            minHeight = 0
        )
        val hasHeader = measurements.size > 1
        val headerPlaceable: List<Placeable>? = if (hasHeader) {
            measurements[0].map { it.measure(headerConstraints) }
        } else {
            null
        }
        val headerHeight = headerPlaceable?.sumOf { it.measuredHeight } ?: 0

        val percentHeight = (constraints.maxHeight * (percentsFillScreen * 0.01)).roundToInt()
        val remainingHeight = (percentHeight - headerHeight).coerceAtLeast(0)
        val contentPlaceable = if (hasHeader) {
            measurements[1]
        } else {
            measurements[0]
        }.map {
            it.measure(
                constraints.copy(
                    minHeight = 0,
                    maxHeight = remainingHeight
                )
            )
        }
        val contentHeight = contentPlaceable.sumOf { it.measuredHeight }

        val minOffsetByPercents = constraints.maxHeight - percentHeight
        val localHeaderHeight = HeaderContentHeight(
            headerHeight = headerHeight,
            contentHeight = contentHeight,
            containerHeight = constraints.maxHeight,
            maxOffset = (constraints.maxHeight - if (pinHeader) {
                headerHeight
            } else {
                0
            }).coerceAtLeast(0),
            minOffset = (constraints.maxHeight -
                (contentHeight + headerHeight)
            ).coerceAtLeast(minOffsetByPercents)
        )
        if (headerContentHeight != localHeaderHeight) {
            headerContentHeight = localHeaderHeight
        }

        layout(constraints.maxWidth, constraints.maxHeight) {
            if (sheetState.isInitialized()) {
                headerPlaceable?.forEach { it.place(0, offset) }
                contentPlaceable.forEach {
                    val diff = (headerContentHeight.containerHeight - it.height) - (offset + headerContentHeight.headerHeight)
                    it.place(0, offset + headerContentHeight.headerHeight + if (sheetState.inRun().not()) diff else 0)
                }
            }
        }
    }
}

interface BottomSheetLayoutAnimator {
    fun animateTo(state: BottomSheetLayoutState)
}

private data class HeaderContentHeight(
    val headerHeight: Int,
    val contentHeight: Int,
    val containerHeight: Int,
    val maxOffset: Int,
    val minOffset: Int
)

@Composable
fun rememberBottomSheetStateHolder(
    initialState: BottomSheetLayoutState = BottomSheetLayoutState.Low
): BottomSheetStateHolder = remember { BottomSheetStateHolder(initialState) }

@Preview
@Composable
private fun BottomSheetLayoutPreview() {
    GymAnaliticsTheme {
        val state = rememberBottomSheetStateHolder(BottomSheetLayoutState.High)
        var height by remember { mutableIntStateOf(300) }
        var scenary by remember { mutableIntStateOf(-1) }
//        LaunchedEffect(Unit) {
//            while (true) {
//                delay(5.seconds)
//                scenary *= -1
//                delay(5.seconds)
//                state.value = when (state.value) {
//                    BottomSheetLayoutState.Low -> BottomSheetLayoutState.High
//                    BottomSheetLayoutState.High -> BottomSheetLayoutState.Low
//                }
//                delay(5.seconds)
//                state.value = when (state.value) {
//                    BottomSheetLayoutState.Low -> BottomSheetLayoutState.High
//                    BottomSheetLayoutState.High -> BottomSheetLayoutState.Low
//                }
//            }
//        }

//        LaunchedEffect(Unit) {
//            while (true) {
//                launch {
//                    val target = if (height == 300) {
//                        600
//                    } else {
//                        300
//                    }
//                    Log.d("BottomSheet", "start height = $height target = $target")
//                    Animatable(initialValue = height.toFloat()).apply {
//                        animateTo(
//                            targetValue = target.toFloat(),
//                            animationSpec = tween(500)
//                        ) {
//                            height = this.value.roundToInt()
//                            Log.d("BottomSheet", "new height = $height")
//                        }
//                    }
//                }.join()
//
//                delay(5.seconds)
//            }
//        }

        BottomSheetLayout(
            modifier = Modifier
                .fillMaxSize(),
            state = state,
            pinHeader = true,
            percentsFillScreen = 50,
            animationSpec = tween(
                durationMillis = 500
            ),
            header = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(Color.Blue)
                )
            }
        ) {
            if (scenary == 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(height.dp)
                        .background(Color.Black)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    items(
                        items = (0 until 10).map { it },
                        key = { it }
                    ) { item ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .fillMaxWidth()
                                .padding(16.dp)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = "№$item",
                                style = defaultTextStyle,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}