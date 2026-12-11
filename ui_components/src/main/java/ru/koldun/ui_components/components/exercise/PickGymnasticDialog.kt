package ru.koldun.ui_components.components.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.domain.entity.GymnasticType
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.components.bottom_sheet_layout.BottomSheetLayoutDialog
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.highTextStyle

@Composable
fun PickGymnasticDialog(
    modifier: Modifier = Modifier,
    gymnasticItems: List<GymnasticType>,
    onPick: (GymnasticType) -> Unit,
    onAddClick: () -> Unit,
    onCancel: () -> Unit
) {
    BottomSheetLayoutDialog(
        modifier = Modifier
            .fillMaxSize(),
        onDismissDialog = onCancel,
        header = null,
        percentsFillScreen = 80
    ) {
        PickGymnastic(
            modifier = modifier,
            gymnasticItems = gymnasticItems,
            onPick = onPick,
            onAddClick = onAddClick
        )
    }
}

@Composable
private fun PickGymnastic(
    modifier: Modifier = Modifier,
    gymnasticItems: List<GymnasticType>,
    onPick: (GymnasticType) -> Unit,
    onAddClick: () -> Unit
) {
    LazyColumn(
        modifier = modifier
            .background(Gray46494C)
            .padding(
                vertical = 8.dp,
                horizontal = 16.dp
            )
    ) {
        itemsIndexed(
            items = gymnasticItems,
            key = { index, _ -> index }
        ) { _, item ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .fillMaxWidth()
                    .background(GrayDCDCDD)
                    .clickable(onClick = { onPick(item) }),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    text = item.name,
                    style = highTextStyle,
                    color = Gray46494C
                )
            }

            HeightSpacer(16.dp)
        }

        item(key = "add new") {
            AddPlusComponent(
                modifier = Modifier
                    .height(200.dp)
                    .fillMaxWidth(),
                onClick = onAddClick
            )
        }
    }
}

@Preview
@Composable
private fun PickGymnasticDialogPreview() {
    GymAnaliticsTheme {
        PickGymnasticDialog(
            gymnasticItems = (0 until 5).map {
                GymnasticType(
                    id = "",
                    name = "Упражнение 1"
                )
            },
            onPick = { },
            onAddClick = { },
            onCancel = { }
        )
    }
}

@Preview
@Composable
private fun PickGymnasticComponentPreview() {
    GymAnaliticsTheme {
        PickGymnastic(
            gymnasticItems = (0 until 5).map {
                GymnasticType(
                    id = "",
                    name = "Упражнение 1"
                )
            },
            onPick = { },
            onAddClick = { }
        )
    }
}