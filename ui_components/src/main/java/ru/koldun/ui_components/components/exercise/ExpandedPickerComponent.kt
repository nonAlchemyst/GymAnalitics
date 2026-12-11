package ru.koldun.ui_components.components.exercise

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.R
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.components.WidthSpacer
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.defaultTextStyle

@Composable
fun <T> ExpandedPickerComponent(
    modifier: Modifier = Modifier,
    expand: MutableState<Boolean>,
    selected: T?,
    list: List<T>,
    animationSpec: FiniteAnimationSpec<IntSize> = tween(250),
    titleContent: @Composable BoxScope.(item: T, expand: Boolean) -> Unit,
    itemContent: @Composable (item: T) -> Unit,
    addNewContent: @Composable (isTitle: Boolean) -> Unit
) {
    Column(
        modifier = modifier
    ) {
        val focusRequester = remember { FocusRequester() }
        val showAddNew = list.isEmpty()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .focusable()
                .clickable(
                    onClick = {
                        if (showAddNew.not()) {
                            expand.value = !expand.value
                        }
                    }
                )
        ) {
            if (showAddNew) {
                addNewContent(true)
            } else {
                selected?.let {
                    titleContent(selected, expand.value)
                }
            }
        }

        LaunchedEffect(expand.value) {
            focusRequester.requestFocus(
                focusDirection = if (expand.value) {
                    FocusDirection.Enter
                } else {
                    FocusDirection.Exit
                }
            )
        }

        AnimatedVisibility(
            modifier = Modifier.fillMaxWidth(),
            visible = expand.value,
            enter = expandVertically(animationSpec),
            exit = shrinkVertically(animationSpec)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                list.forEach { item ->
                    HeightSpacer(8.dp)
                    itemContent(item)
                }

                if (showAddNew.not()) {
                    HeightSpacer(8.dp)
                    addNewContent(false)
                }
            }
        }
    }
}

@Preview
@Composable
private fun ExpandedPickerComponentPreview() {
    GymAnaliticsTheme {
        ExpandedPickerComponent(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(GrayDCDCDD),
            expand = remember { mutableStateOf(true) },
            selected = "123",
            list = listOf(
                "124",
                "125",
                "126",
                "127"
            ),
            titleContent = { item, expand ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        text = item,
                        style = defaultTextStyle,
                        color = Gray46494C
                    )

                    WidthSpacer(16.dp)

                    Icon(
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(if (expand) 180f else 0f),
                        painter = painterResource(R.drawable.ic_chevron),
                        contentDescription = null
                    )
                }
            },
            itemContent = { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item,
                        style = defaultTextStyle,
                        color = Gray46494C
                    )
                }
            },
            addNewContent = { isTitle ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        text = "Добавить",
                        style = defaultTextStyle,
                        color = Gray46494C
                    )

                    if (isTitle) {
                        WidthSpacer(16.dp)

                        Icon(
                            modifier = Modifier
                                .size(16.dp),
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = null
                        )
                    }
                }
            }
        )
    }
}