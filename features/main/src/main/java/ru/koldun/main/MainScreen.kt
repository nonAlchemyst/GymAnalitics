package ru.koldun.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.common.dateAsString
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.components.exercise.DeleteDialog
import ru.koldun.ui_components.components.exercise.SwipeToRevealItem
import ru.koldun.ui_components.ui.theme.Black1D1D1D
import ru.koldun.ui_components.ui.theme.Blue121420
import ru.koldun.ui_components.ui.theme.Blue8D99AE
import ru.koldun.ui_components.ui.theme.Gray2E3441
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.Gray94969E
import ru.koldun.ui_components.ui.theme.GrayC5C3C6
import ru.koldun.ui_components.ui.theme.GrayC5C5C5
import ru.koldun.ui_components.ui.theme.GrayDCDCDD
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.Redd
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
                    .background(Black1D1D1D)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.title),
                    style = highBoldTextStyle,
                    color = GrayC5C5C5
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
            .background(Black1D1D1D)
            .padding(horizontal = 16.dp)
    ) {
        if (state.history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GrayC5C5C5)
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.empty_list_title),
                        style = highTextStyle,
                        textAlign = TextAlign.Center,
                        color = Color.Black
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                item("top spacer") { HeightSpacer(height = 16.dp) }

                itemsIndexed(
                    items = state.history,
                    key = { _, item -> item.id }
                ) { index, item ->
                    SwipeToRevealItem(
                        content = {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .fillMaxWidth()
                                    .background(GrayC5C5C5)
                                    .padding(8.dp)
                                    .clickable(
                                        onClick = {
                                            handleIntent(MainIntent.OpenExercise(item.id))
                                        }
                                    )
                            ) {
                                Text(
                                    text = item.dateStr,
                                    style = highTextStyle,
                                    color = Color.Black
                                )

                                HeightSpacer(height = 8.dp)

                                Text(
                                    text = stringResource(R.string.item_gymnastics_count, item.gymnasticsCount),
                                    style = defaultTextStyle,
                                    color = Color.Black
                                )

                                HeightSpacer(height = 8.dp)

                                Text(
                                    text = stringResource(R.string.item_sets_count, item.setsCount),
                                    style = defaultTextStyle,
                                    color = Color.Black
                                )
                            }
                        },
                        removeContent = {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .fillMaxSize()
                                    .background(Redd)
                                    .clickable(
                                        onClick = {
                                            handleIntent(MainIntent.DeleteExerciseClick(item.id))
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    modifier = Modifier
                                        .size(24.dp),
                                    painter = painterResource(ru.koldun.ui_components.R.drawable.ic_trash),
                                    contentDescription = null,
                                    tint = Black1D1D1D
                                )
                            }
                        }
                    )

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
                .height(48.dp),
            colors = ButtonColors(
                containerColor = GrayC5C5C5,
                contentColor = Color.Transparent,
                disabledContainerColor = GrayC5C5C5,
                disabledContentColor = Color.Transparent
            ),
            onClick = {
                handleIntent(MainIntent.StartNewExercise)
            },
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = stringResource(R.string.create_new_exercise),
                color = Color.Black,
                style = defaultBoldTextStyle
            )
        }

        HeightSpacer(height = 8.dp)
    }

    if (state.exerciseIdToDelete != null) {
        DeleteDialog(
            onDelete = { handleIntent(MainIntent.DeleteExercise(state.exerciseIdToDelete)) },
            onCancel = { handleIntent(MainIntent.CancelDeleteExercise) }
        )
    }
}

@Composable
private fun LoadingMainScreen(
    paddingValues: PaddingValues
) {
    Box(
        modifier = Modifier
            .padding(paddingValues)
            .background(Black1D1D1D)
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .size(48.dp),
            strokeWidth = 5.dp,
            color = GrayC5C5C5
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
                        id = it.toString(),
                        dateStr = System.currentTimeMillis().dateAsString().replaceFirstChar { char -> char.uppercase() },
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
