package ru.koldun.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.ui.theme.Blue8D99AE
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GrayC5C3C6
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.defaultBoldTextStyle
import ru.koldun.ui_components.ui.theme.defaultTextStyle
import ru.koldun.ui_components.ui.theme.highBoldTextStyle
import ru.koldun.ui_components.ui.theme.highTextStyle

@Composable
fun MainScreen(
    handleIntent: (MainIntent) -> Unit,
    state: MainState
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Gray46494C)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.title),
                    style = highBoldTextStyle,
                    color = GrayDCDCDD
                )
            }
        }
    ) { paddingValues ->
        when (state) {
            is MainState.Content -> {
                ContentMainScreen(
                    handleIntent = handleIntent,
                    state = state,
                    paddingValues = paddingValues
                )
            }

            is MainState.Loading -> {
                LoadingMainScreen(
                    paddingValues = paddingValues
                )
            }
        }
    }
}

@Composable
private fun ContentMainScreen(
    handleIntent: (MainIntent) -> Unit,
    state: MainState.Content,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .background(GrayC5C3C6)
            .padding(horizontal = 16.dp)
    ) {
        if (state.history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Gray46494C)
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.empty_list_title),
                        style = highTextStyle,
                        textAlign = TextAlign.Center,
                        color = GrayDCDCDD
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                item("header") {
                    HeightSpacer(height = 16.dp)
                }

                itemsIndexed(
                    items = state.history,
                    key = { index, _ -> index }
                ) { index, item ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .fillMaxWidth()
                            .background(Gray46494C)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = item.dateStr,
                            style = highTextStyle,
                            color = GrayDCDCDD
                        )

                        HeightSpacer(height = 8.dp)

                        Text(
                            text = stringResource(R.string.item_gymnastics_count, item.gymnasticsCount),
                            style = defaultTextStyle,
                            color = GrayDCDCDD
                        )

                        HeightSpacer(height = 8.dp)

                        Text(
                            text = stringResource(R.string.item_sets_count, item.setsCount),
                            style = defaultTextStyle,
                            color = GrayDCDCDD
                        )
                    }

                    if (index != state.history.lastIndex) {
                        HeightSpacer(height = 8.dp)
                    }
                }
            }

            HeightSpacer(height = 16.dp)
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(GrayC5C3C6),
            colors = ButtonColors(
                containerColor = Gray46494C,
                contentColor = Color.Transparent,
                disabledContainerColor = Gray46494C,
                disabledContentColor = Color.Transparent
            ),
            onClick = {
                handleIntent(MainIntent.StartNewExercise)
            },
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = stringResource(R.string.create_new_exercise),
                color = GrayDCDCDD,
                style = defaultBoldTextStyle
            )
        }

        HeightSpacer(height = 8.dp)
    }
}

@Composable
private fun LoadingMainScreen(
    paddingValues: PaddingValues
) {
    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(48.dp),
            strokeWidth = 5.dp,
            color = Blue8D99AE
        )
    }
}

@Preview
@Composable
private fun ContentMainScreenPreview() {
    GymAnaliticsTheme {
        MainScreen(
            handleIntent = {},
            state = MainState.Content(
                history = (0 until 10).map {
                    MainState.Content.UiExercise(
                        dateStr = "Пн 23.11.26",
                        gymnasticsCount = 5,
                        setsCount = 20
                    )
                }
            )
        )
    }
}

@Preview
@Composable
private fun EmptyContentMainScreenPreview() {
    GymAnaliticsTheme {
        MainScreen(
            handleIntent = {},
            state = MainState.Content(
                history = emptyList()
            )
        )
    }
}

@Preview
@Composable
private fun LoadingMainScreenPreview() {
    GymAnaliticsTheme {
        MainScreen(
            handleIntent = {},
            state = MainState.Loading
        )
    }
}
