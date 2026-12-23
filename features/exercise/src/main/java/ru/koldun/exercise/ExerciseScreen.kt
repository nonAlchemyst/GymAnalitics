package ru.koldun.exercise

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.koldun.common.dateAsString
import ru.koldun.ui_components.components.HeightSpacer
import ru.koldun.ui_components.components.exercise.AddPlusComponent
import ru.koldun.ui_components.components.exercise.CreateGymnasticDialog
import ru.koldun.ui_components.components.exercise.CreateMeasurementDialog
import ru.koldun.ui_components.components.exercise.CreateEditRepDialog
import ru.koldun.ui_components.components.exercise.CreateEditRepDialogType
import ru.koldun.ui_components.components.exercise.DeleteDialog
import ru.koldun.ui_components.components.exercise.GymnasticItemComponent
import ru.koldun.ui_components.components.exercise.PickGymnasticDialog
import ru.koldun.ui_components.components.exercise.RepUiComponent
import ru.koldun.ui_components.components.exercise.SwipeToRevealItem
import ru.koldun.ui_components.ui.theme.Black1D1D1D
import ru.koldun.ui_components.ui.theme.GrayC5C5C5
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme
import ru.koldun.ui_components.ui.theme.highBoldTextStyle

@Composable
fun ExerciseScreen(
    handleIntent: (ExerciseIntent) -> Unit,
    state: ExerciseState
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
                    text = stringResource(R.string.exercise_title).format(
                        when (state) {
                            is ExerciseState.Loading -> "..."
                            is ExerciseState.Content -> state.date.dateAsString()
                        }
                    ),
                    style = highBoldTextStyle,
                    color = GrayC5C5C5
                )
            }
        }
    ) { paddingValues ->
        when (state) {
            is ExerciseState.Loading -> ExerciseLoadingScreen(paddingValues)
            is ExerciseState.Content -> ExerciseContentScreen(paddingValues, handleIntent, state)
        }
    }
}

@Composable
private fun ExerciseContentScreen(
    paddingValues: PaddingValues,
    handleIntent: (ExerciseIntent) -> Unit,
    state: ExerciseState.Content
) {
    LazyColumn(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .background(Black1D1D1D)
            .padding(horizontal = 16.dp)
    ) {
        item(key = "top spacer") { HeightSpacer(16.dp) }

        itemsIndexed(
            items = state.gymnastics,
            key = { _, item -> item.id }
        ) { index, item ->
            SwipeToRevealItem(
                modifier = Modifier
                    .animateItem(fadeOutSpec = tween(300)),
                content = {
                    GymnasticItemComponent(
                        modifier = Modifier
                            .fillMaxWidth(),
                        name = item.name,
                        addBtnName = stringResource(R.string.exercise_item_add).uppercase(),
                        reps = item.reps.map {
                            RepUiComponent(
                                id = it.id,
                                count = it.count,
                                measurement = it.measurement,
                                measurementCount = it.measurementCount
                            )
                        },
                        onRepClick = { id -> handleIntent(ExerciseIntent.RepClick(item.id, id)) },
                        onAddSetClick = { handleIntent(ExerciseIntent.NewSetClick(item.id)) }
                    )
                },
                onRemoveClick = {
                    handleIntent(ExerciseIntent.DeleteGymnasticClick(item.id))
                }
            )

            if (index != state.gymnastics.lastIndex) {
                HeightSpacer(8.dp)
            }
        }

        item(key = "add gymnastic") {
            AddPlusComponent(
                modifier = Modifier
                    .height(200.dp)
                    .fillMaxWidth(),
                onClick = { handleIntent(ExerciseIntent.NewGymnasticClick) }
            )
        }
    }

    when (val data = state.sheetHistory.getLast()) {
        is BottomSheetData.ShowAddGymnastic -> {
            PickGymnasticDialog(
                gymnasticItems = data.gymnastics,
                onPick = { handleIntent(ExerciseIntent.GymnasticAdd(it.id)) },
                onAddClick = { handleIntent(ExerciseIntent.NewGymnasticCreate) },
                onCancel = { handleIntent(ExerciseIntent.GymnasticAddCancel) }
            )
        }

        is BottomSheetData.ShowAddNewRep -> {
            CreateEditRepDialog(
                type = CreateEditRepDialogType.CREATE,
                count = 1,
                measurement = data.measurements.firstOrNull(),
                measurementCount = 1f,
                measurements = data.measurements,
                onEdit = { count, measurementId, measurementCount ->
                    handleIntent(ExerciseIntent.NewSetCreated(
                        exerciseGymnasticId = data.exerciseGymnasticId,
                        count = count,
                        measurementId = measurementId,
                        measurementCount = measurementCount
                    ))
                },
                onAddMeasurement = { handleIntent(ExerciseIntent.NewMeasurementCreateClick) },
                onCancel = { handleIntent(ExerciseIntent.NewSetCancel) }
            )
        }

        is BottomSheetData.ShowEditRep -> {
            CreateEditRepDialog(
                type = CreateEditRepDialogType.EDIT,
                count = data.repCount,
                measurement = data.repMeasurement,
                measurementCount = data.repMeasurementCount,
                measurements = data.measurements,
                onEdit = { count, measurementId, measurementCount ->
                    handleIntent(ExerciseIntent.RepEdited(
                        exerciseGymnasticId = data.exerciseGymnasticId,
                        repId = data.repId,
                        newRepCount = count,
                        newRepMeasurementId = measurementId,
                        newRepMeasurementCount = measurementCount
                    ))
                },
                onAddMeasurement = { handleIntent(ExerciseIntent.NewMeasurementCreateClick) },
                onCancel = { handleIntent(ExerciseIntent.NewSetCancel) }
            )
        }

        is BottomSheetData.ShowCreateNewGymnastic -> {
            CreateGymnasticDialog(
                onCreate = { handleIntent(ExerciseIntent.NewGymnasticCreated(it)) },
                onCancel = { handleIntent(ExerciseIntent.NewGymnasticCancel) }
            )
        }

        is BottomSheetData.ShowCreateNewMeasurement -> {
            CreateMeasurementDialog(
                onCreate = { handleIntent(ExerciseIntent.NewMeasurementCreated(it)) },
                onCancel = { handleIntent(ExerciseIntent.NewMeasurementCreateCancel) }
            )
        }

        is BottomSheetData.ShowDelete -> {
            DeleteDialog(
                onDelete = { handleIntent(ExerciseIntent.DeleteGymnastic(data.exerciseGymnasticId)) },
                onCancel = { handleIntent(ExerciseIntent.CancelDeleteGymnastic) }
            )
        }

        null -> { }
    }
}

@Composable
private fun ExerciseLoadingScreen(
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
private fun ContentExerciseScreenPreview() {
    GymAnaliticsTheme {
        ExerciseScreen(
            handleIntent = {},
            state = ExerciseState.Content(
                date = System.currentTimeMillis(),
                updateAt = System.currentTimeMillis(),
                gymnastics = (0 until 3).map {
                    ExerciseState.Content.UiGymnastic(
                        id = it.toString(),
                        name = "Gymnastic $it",
                        reps = listOf(
                            ExerciseState.Content.UiRep(
                                id = "1",
                                count = 12,
                                measurement = "kg",
                                measurementCount = 60f
                            )
                        )
                    )
                }
            )
        )
    }
}

@Preview
@Composable
private fun LoadingExerciseScreenPreview() {
    GymAnaliticsTheme {
        ExerciseScreen(
            handleIntent = {},
            state = ExerciseState.Loading
        )
    }
}