package ru.koldun.ui_components.components.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import ru.koldun.ui_components.components.bottom_sheet_layout.RunHideDialog
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.defaultBoldTextStyle
import ru.koldun.ui_components.ui.theme.highBoldTextStyle

@Composable
fun DeleteDialog(
    modifier: Modifier = Modifier,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    BottomSheetLayoutDialog(
        modifier = Modifier
            .fillMaxSize(),
        onDismissDialog = onCancel,
        header = null
    ) {
        DeleteComponent(
            modifier = modifier,
            onDelete = onDelete,
            scope = this
        )
    }
}

@Composable
private fun DeleteComponent(
    modifier: Modifier,
    onDelete: () -> Unit,
    scope: RunHideDialog
) {
    Column(
        modifier = modifier
            .background(Gray46494C)
    ) {
        HeightSpacer(8.dp)

        Text(
            modifier = Modifier
                .fillMaxWidth(),
            text = stringResource(R.string.delete_dialog_title),
            style = highBoldTextStyle,
            color = GrayDCDCDD,
            textAlign = TextAlign.Center
        )

        HeightSpacer(16.dp)

        Button(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .fillMaxWidth()
                .height(48.dp),
            onClick = onDelete,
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
                text = stringResource(R.string.delete_dialog_delete).uppercase(),
                style = defaultBoldTextStyle,
                color = Gray46494C,
                textAlign = TextAlign.Center
            )
        }

        HeightSpacer(8.dp)

        Button(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .fillMaxWidth()
                .height(48.dp),
            onClick = { scope.hide() },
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
                text = stringResource(R.string.delete_dialog_cancel).uppercase(),
                style = defaultBoldTextStyle,
                color = Gray46494C,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun DeleteComponentPreview() {
    GymAnaliticsTheme {
        DeleteComponent(
            modifier = Modifier,
            onDelete = {},
            scope = object : RunHideDialog {
                override fun runAndHide(block: () -> Unit) {
                    TODO("Not yet implemented")
                }

                override fun hide() {
                    TODO("Not yet implemented")
                }
            }
        )
    }
}

@Preview
@Composable
private fun DeleteDialogPreview() {
    GymAnaliticsTheme {
        DeleteDialog(
            onDelete = {},
            onCancel = {}
        )
    }
}