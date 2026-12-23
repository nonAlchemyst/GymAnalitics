package ru.koldun.ui_components.components.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.R
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.ui.theme.Black1D1D1D
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.Redd
import kotlin.math.roundToInt

enum class SwipeState { Closed, Open }

@Composable
fun SwipeToRevealItem(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
    onRemoveClick: () -> Unit,
    divider: Dp = 16.dp
) {
    SwipeToRevealItem(
        modifier = modifier,
        content = content,
        removeContent = { DefaultRemoveComponent(onRemoveClick) },
        divider = divider
    )
}

@Composable
fun SwipeToRevealItem(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
    removeContent: @Composable () -> Unit,
    divider: Dp = 16.dp
) {
    var actionWidthPx by remember { mutableFloatStateOf(0f) }
    val dividerPx = with(LocalDensity.current) { divider.toPx().roundToInt() }

    val state = remember {
        AnchoredDraggableState(
            initialValue = SwipeState.Closed,
            anchors = DraggableAnchors { SwipeState.Closed at 0f },
        )
    }

    SubcomposeLayout(
        modifier = modifier
            .fillMaxWidth()
            .anchoredDraggable(
                state = state,
                orientation = Orientation.Horizontal
            )
    ) { constraints ->
        val contentPlaceable = subcompose("content", content)
            .first()
            .measure(constraints)
        val width = contentPlaceable.width

        val actionPlaceable = subcompose("action", removeContent)
            .first()
            .measure(Constraints(
                minHeight = 0,
                maxHeight = contentPlaceable.height,
                minWidth = 0,
                maxWidth = contentPlaceable.height
            ))

        val actionWidth = actionPlaceable.width
        if (actionWidth != actionWidthPx.toInt()) {
            actionWidthPx = actionWidth.toFloat()
            state.updateAnchors(
                DraggableAnchors {
                    SwipeState.Closed at 0f
                    SwipeState.Open at -actionWidth.toFloat()
                }
            )
        }

        val height = maxOf(contentPlaceable.height, actionPlaceable.height)

        layout(width, height) {
            contentPlaceable.place(state.requireOffset().roundToInt(), 0)
            actionPlaceable.place(dividerPx + width + state.requireOffset().roundToInt(), 0)
        }
    }
}

@Composable
private fun DefaultRemoveComponent(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .fillMaxHeight()
            .width(72.dp)
            .background(Redd)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier
                .size(24.dp),
            painter = painterResource(R.drawable.ic_trash),
            contentDescription = null,
            tint = Black1D1D1D
        )
    }
}

@Preview
@Composable
private fun RemovableComponentPreview() {
    GymAnaliticsTheme {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
        ) {
            items(
                items = (0 until 10).map { it },
                key = { it }
            ) {
                SwipeToRevealItem(
                    modifier = Modifier,
                    content = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Gray)
                        ) {
                            Text(
                                text = "Text"
                            )
                        }
                    },
                    removeContent = {
                        Box(
                            modifier = Modifier
                                .background(Color.Red)
                        ) {
                            Icon(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(24.dp),
                                painter = painterResource(R.drawable.ic_plus),
                                contentDescription = null
                            )
                        }
                    }
                )

                HeightSpacer(16.dp)
            }
        }
    }
}