package ru.koldun.ui_components.components.exercise

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ru.koldun.domain.entity.MeasurementType
import ru.koldun.ui_components.R
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.components.WidthSpacer
import ru.koldun.ui_components.components.bottom_sheet_layout.BottomSheetLayoutDialog
import ru.koldun.ui_components.components.utils.SuffixVisualTransformation
import ru.koldun.ui_components.components.utils.shake
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.defaultBoldTextStyle
import ru.koldun.ui_components.ui.theme.highBoldTextStyle

enum class CreateEditRepDialogType {
    CREATE, EDIT
}

@Composable
fun CreateEditRepDialog(
    modifier: Modifier = Modifier,
    type: CreateEditRepDialogType = CreateEditRepDialogType.CREATE,
    count: Int,
    measurement: MeasurementType?,
    measurementCount: Float,
    measurements: List<MeasurementType>,
    onEdit: (count: Int, measurementId: String, measurementCount: Float) -> Unit,
    onAddMeasurement: () -> Unit,
    onCancel: () -> Unit
) {
    BottomSheetLayoutDialog(
        modifier = Modifier
            .fillMaxSize(),
        onDismissDialog = onCancel,
        header = null
    ) {
        CreateEditRepComponent(
            modifier = modifier,
            type = type,
            count = count,
            measurement = measurement,
            measurementCount = measurementCount,
            measurements = measurements,
            onEdit = onEdit,
            onAddMeasurement = onAddMeasurement
        )
    }
}

@Composable
private fun CreateEditRepComponent(
    modifier: Modifier = Modifier,
    type: CreateEditRepDialogType = CreateEditRepDialogType.CREATE,
    count: Int,
    measurement: MeasurementType?,
    measurementCount: Float,
    measurements: List<MeasurementType>,
    onEdit: (count: Int, measurementId: String, measurementCount: Float) -> Unit,
    onAddMeasurement: () -> Unit
) {
    val animationSpec = remember { tween<IntSize>(250, easing = FastOutLinearInEasing) }

    Column(
        modifier = modifier
            .background(Gray46494C)
            .padding(
                vertical = 8.dp,
                horizontal = 16.dp
            )
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth(),
            text = stringResource(
                when (type) {
                    CreateEditRepDialogType.CREATE -> R.string.create_rep_title
                    CreateEditRepDialogType.EDIT -> R.string.edit_rep_title
                }
            ),
            style = highBoldTextStyle,
            color = GrayDCDCDD
        )

        HeightSpacer(16.dp)

        var newCount by remember { mutableStateOf(count.toString()) }
        var newMeasurement by remember { mutableStateOf(measurement) }
        var newMeasurementCount by remember { mutableStateOf(measurementCount.toString()) }

        val focusRequester = remember { FocusRequester() }
        val countInteractionSource = rememberTextFieldInteraction(newCount) {
            newCount = it.intToString(1)
        }

        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .focusRequester(focusRequester),
            value = newCount,
            textStyle = defaultBoldTextStyle,
            onValueChange = { newValue -> newCount = newValue },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = GrayDCDCDD,
                unfocusedContainerColor = GrayDCDCDD,
                focusedTextColor = Gray46494C,
                unfocusedTextColor = Gray46494C
            ),
            shape = RoundedCornerShape(8.dp),
            visualTransformation = SuffixVisualTransformation(
                suffix = " " + when (newCount.toInt(1)) {
                    1 -> stringArrayResource(R.array.create_rep_reps_count_suffix)[0]
                    in 2..4 -> stringArrayResource(R.array.create_rep_reps_count_suffix)[1]
                    else -> stringArrayResource(R.array.create_rep_reps_count_suffix)[2]
                }
            ),
            interactionSource = countInteractionSource
        )

        HeightSpacer(16.dp)

        val expand = remember { mutableStateOf(false) }
        var measurementShowError by remember { mutableStateOf(false) }
        ExpandedPickerComponent(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(GrayDCDCDD)
                .focusable()
                .shake(
                    enabled = measurementShowError,
                    onAnimationFinish = { measurementShowError = false }
                ),
            expand = expand,
            selected = newMeasurement,
            list = measurements,
            animationSpec = animationSpec,
            titleContent = { item, expand ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        text = item.name,
                        style = defaultBoldTextStyle,
                        color = Gray46494C
                    )

                    WidthSpacer(16.dp)

                    Icon(
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(if (expand) 180f else 0f),
                        painter = painterResource(R.drawable.ic_chevron),
                        contentDescription = null,
                        tint = Gray46494C
                    )
                }
            },
            itemContent = { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = {
                            newMeasurement = item
                            expand.value = false
                        })
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.name,
                        style = defaultBoldTextStyle,
                        color = Gray46494C
                    )
                }
            },
            addNewContent = { isTitle ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAddMeasurement)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        text = stringResource(R.string.create_rep_add_measurement),
                        style = defaultBoldTextStyle,
                        color = Gray46494C
                    )

                    if (isTitle) {
                        WidthSpacer(16.dp)

                        Icon(
                            modifier = Modifier
                                .size(16.dp),
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = null,
                            tint = Gray46494C
                        )
                    }
                }
            }
        )

        HeightSpacer(16.dp)

        val measurementCountInteractionSource = rememberTextFieldInteraction(newMeasurementCount) {
            newMeasurementCount = it.floatToString(1f)
        }

        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .focusRequester(focusRequester),
            value = newMeasurementCount,
            visualTransformation = SuffixVisualTransformation(" ${newMeasurement?.name ?: ""}"),
            textStyle = defaultBoldTextStyle,
            onValueChange = { newValue -> newMeasurementCount = newValue },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = GrayDCDCDD,
                unfocusedContainerColor = GrayDCDCDD,
                focusedTextColor = Gray46494C,
                unfocusedTextColor = Gray46494C
            ),
            shape = RoundedCornerShape(8.dp),
            interactionSource = measurementCountInteractionSource
        )

        HeightSpacer(16.dp)

        val buttonFocusRequester = remember("ButtonFocusRequester") { FocusRequester() }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .focusRequester(buttonFocusRequester)
                .focusable(),
            onClick = {
                buttonFocusRequester.requestFocus(FocusDirection.Exit)
                newMeasurement?.let { newMeasurement ->
                    onEdit(
                        newCount.toInt(1),
                        newMeasurement.id,
                        newMeasurementCount.toFloat(1f)
                    )
                } ?: run {
                    measurementShowError = true
                }
            },
            colors = ButtonColors(
                containerColor = GrayDCDCDD,
                contentColor = Color.Transparent,
                disabledContainerColor = GrayDCDCDD,
                disabledContentColor = Color.Transparent
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth(),
                text = stringResource(
                    when (type) {
                        CreateEditRepDialogType.CREATE -> R.string.create_gymnastic_create_button
                        CreateEditRepDialogType.EDIT -> R.string.edit_button
                    }
                ).uppercase(),
                style = defaultBoldTextStyle,
                color = Gray46494C,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun String?.toInt(minimumValue: Int): Int =
    this?.toIntOrNull()?.coerceAtLeast(minimumValue) ?: minimumValue

private fun String?.toFloat(minimumValue: Float): Float =
    this?.toFloatOrNull()?.coerceAtLeast(minimumValue) ?: minimumValue
private fun String?.intToString(minimumValue: Int): String =
    toInt(minimumValue).toString()

private fun String?.floatToString(minimumValue: Float): String =
    toFloat(minimumValue).toString()
@Composable
private fun rememberTextFieldInteraction(value: String, block: (String) -> Unit): MutableInteractionSource {
    val focusInteractionSource = remember { MutableInteractionSource() }
    val isFocused = focusInteractionSource.collectIsFocusedAsState().value
    LaunchedEffect(value, isFocused) {
        if (!isFocused) {
            block(value)
        }
    }

    return focusInteractionSource
}

@Preview
@Composable
private fun CreateEditRepComponentPreview() {
    GymAnaliticsTheme {
        CreateEditRepComponent(
            type = CreateEditRepDialogType.EDIT,
            count = 12,
            measurement = MeasurementType("", "кг"),
            measurementCount = 60f,
            measurements = listOf(MeasurementType("","кг"), MeasurementType("","пл")),
            onEdit = { _, _, _ -> },
            onAddMeasurement = { }
        )
    }
}

@Preview
@Composable
private fun CreateEditRepDialogPreview() {
    GymAnaliticsTheme {
        var measurement by remember { mutableStateOf(MeasurementType("", "кг")) }
        var count by remember { mutableIntStateOf(12) }
        var measurementCount by remember { mutableFloatStateOf(60f) }

        CreateEditRepDialog(
            count = count,
            measurement = measurement,
            measurementCount = measurementCount,
            measurements = listOf(MeasurementType("","кг"), MeasurementType("","пл")),
            onEdit = { _, _, _ -> },
            onAddMeasurement = { },
            onCancel = { }
        )
    }
}