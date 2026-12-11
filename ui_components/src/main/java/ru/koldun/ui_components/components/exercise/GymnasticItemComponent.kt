package ru.koldun.ui_components.components.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.ui.theme.Gray70747D
import ru.koldun.ui_components.ui.theme.GrayC5C5C5
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.highBoldTextStyle
import ru.koldun.ui_components.ui.theme.highTextStyle

@Composable
fun GymnasticItemComponent(
    modifier: Modifier,
    name: String,
    addBtnName: String,
    sets: List<SetUiComponent>,
    onSetClick: (position: Int) -> Unit,
    onAddSetClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GrayC5C5C5)
            .padding(8.dp)
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth(),
            text = name,
            style = highBoldTextStyle,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        HeightSpacer(16.dp)

        sets.forEachIndexed { index, set ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClick = { onSetClick(index) }
                    )
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    text = "${set.count} x ${set.measurementCount} ${set.measurement}",
                    style = highTextStyle,
                    color = Color.Black
                )
            }

            HeightSpacer(8.dp)
        }

        Button(
            modifier = Modifier
                .fillMaxWidth(),
            onClick = onAddSetClick,
            colors = ButtonColors(
                containerColor = Gray70747D,
                contentColor = Color.Transparent,
                disabledContainerColor = Gray70747D,
                disabledContentColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                text = addBtnName,
                style = highBoldTextStyle,
                color = GrayC5C5C5,
                textAlign = TextAlign.Center
            )
        }
    }
}

data class SetUiComponent(
    val count: Int,
    val measurement: String,
    val measurementCount: Float
)

@Preview
@Composable
private fun GymnasticItemComponentPreview() {
    GymAnaliticsTheme {
        GymnasticItemComponent(
            modifier = Modifier
                .fillMaxWidth(),
            name = "Жим штанги лёжа",
            addBtnName = "Добавить".uppercase(),
            sets = listOf(
                SetUiComponent(
                    count = 10,
                    measurement = "кг",
                    measurementCount = 60f
                ),
                SetUiComponent(
                    count = 10,
                    measurement = "кг",
                    measurementCount = 60f
                ),
                SetUiComponent(
                    count = 10,
                    measurement = "кг",
                    measurementCount = 60f
                ),
                SetUiComponent(
                    count = 10,
                    measurement = "кг",
                    measurementCount = 60f
                ),SetUiComponent(
                    count = 10,
                    measurement = "кг",
                    measurementCount = 60f
                ),
            ),
            onSetClick = { },
            onAddSetClick = { }
        )
    }
}