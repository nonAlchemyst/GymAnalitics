package ru.koldun.ui_components.components.exercise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.R
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayC5C5C5
import ru.koldun.ui_components.ui.theme.GrayDCDCDD

@Composable
fun AddPlusComponent(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clickable(onClick = onClick)
    ) {
        Icon(
            modifier = Modifier
                .padding(all = 32.dp)
                .fillMaxWidth(),
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = null,
            tint = GrayC5C5C5
        )
    }
}