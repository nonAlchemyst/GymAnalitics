package ru.koldun.ui_components.components.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.R
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.components.bottom_sheet_layout.BottomSheetLayoutDialog
import ru.koldun.ui_components.components.utils.shake
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.Redd
import ru.koldun.ui_components.ui.theme.defaultBoldTextStyle
import ru.koldun.ui_components.ui.theme.defaultTextStyle
import ru.koldun.ui_components.ui.theme.highBoldTextStyle

@Composable
fun CreateGymnasticDialog(
    modifier: Modifier = Modifier,
    onCreate: (name: String) -> Unit,
    onCancel: () -> Unit
) {
    BottomSheetLayoutDialog(
        modifier = Modifier
            .fillMaxSize(),
        onDismissDialog = onCancel,
        header = null
    ) {
        CreateGymnastic(
            modifier = modifier,
            onCreate = onCreate
        )
    }
}

@Composable
private fun CreateGymnastic(
    modifier: Modifier = Modifier,
    onCreate: (name: String) -> Unit,
) {
    Column(
        modifier = modifier
            .background(Gray46494C)
            .padding(
                vertical = 8.dp,
                horizontal = 16.dp
            )
    ) {
        var enteredName by remember { mutableStateOf("") }
        var showError by remember { mutableStateOf(false) }

        Text(
            modifier = Modifier
                .fillMaxWidth(),
            text = stringResource(R.string.create_gymnastic_title),
            style = highBoldTextStyle,
            color = GrayDCDCDD
        )

        HeightSpacer(16.dp)

        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .shake(
                    enabled = showError,
                    onAnimationFinish = { showError = false }
                ),
            value = enteredName,
            placeholder = if (enteredName.isEmpty()) {
                {
                    Text(
                        modifier = Modifier
                            .fillMaxSize(),
                        text = stringResource(R.string.create_gymnastic_hint),
                        style = defaultTextStyle,
                        color = Gray46494C
                    )
                }
            } else {
                null
            },
            isError = showError,
            textStyle = defaultBoldTextStyle,
            onValueChange = { newValue -> enteredName = newValue },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = GrayDCDCDD,
                unfocusedContainerColor = GrayDCDCDD,
                focusedTextColor = Gray46494C,
                unfocusedTextColor = Gray46494C,
                focusedIndicatorColor = Gray46494C,
                disabledIndicatorColor = Gray46494C,
                unfocusedIndicatorColor = Gray46494C,
                errorIndicatorColor = Redd,
                errorTextColor = Redd,
                errorContainerColor = GrayDCDCDD
            ),
            shape = RoundedCornerShape(8.dp)
        )

        HeightSpacer(16.dp)

        Button(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .fillMaxWidth()
                .height(48.dp),
            onClick = {
                if (enteredName.isEmpty()) {
                    showError = true
                } else {
                    onCreate(enteredName)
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
                text = stringResource(R.string.create_gymnastic_create_button).uppercase(),
                style = defaultBoldTextStyle,
                color = Gray46494C,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun CreateGymnasticComponentPreview() {
    GymAnaliticsTheme {
        CreateGymnastic(
            modifier = Modifier
                .fillMaxWidth(),
            onCreate = { }
        )
    }
}

@Preview
@Composable
private fun CreateGymnasticDialogPreview() {
    GymAnaliticsTheme {
        CreateGymnasticDialog(
            modifier = Modifier
                .fillMaxWidth(),
            onCreate = { },
            onCancel = { }
        )
    }
}