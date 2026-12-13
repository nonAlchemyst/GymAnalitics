package ru.koldun.exercise

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.koldun.common.BaseViewModel
import ru.koldun.domain.Either.Companion.chainOfThree
import ru.koldun.common.Exercise
import ru.koldun.common.InternalStateHolder
import ru.koldun.domain.ExerciseRepository
import ru.koldun.domain.ExerciseResultError
import ru.koldun.domain.entity.UpdateExercise

typealias DomainExercise = ru.koldun.domain.entity.Exercise

class ExerciseViewModel(
    private val exerciseRepository: ExerciseRepository
): BaseViewModel<ExerciseState, ExerciseIntent, Exercise>(
    initialState = ExerciseState.Loading
) {
    private val internal = InternalStateHolder<InternalExerciseState>(
        initial = InternalExerciseState.Loading
    )

    override val uiState: StateFlow<ExerciseState> = internal.state.map {
        mapInternalState(it)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = initialState
    )

    override fun initialize(route: Exercise) {
        route.exerciseId?.let { id ->
            openExercise(id)
        } ?: run {
            createExercise()
        }
    }

    override fun handleIntent(intent: ExerciseIntent) {
        when (intent) {
            is ExerciseIntent.NewGymnasticClick -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(
                        sheetHistory = state.sheetHistory.add(
                            sheetData = BottomSheetData.ShowAddGymnastic(
                                gymnastics = state.allGymnastics
                            )
                        )
                    )
                }
            }
            is ExerciseIntent.NewGymnasticCancel -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(sheetHistory = state.sheetHistory.removeLast())
                }
            }
            is ExerciseIntent.GymnasticAddCancel -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(sheetHistory = state.sheetHistory.removeLast())
                }
            }
            is ExerciseIntent.GymnasticAdd -> {
                internal.runForState<InternalExerciseState.Content> { state ->
                    addNewGymnastic(
                        state = state.copy(sheetHistory = state.sheetHistory.removeLast()),
                        id = intent.gymnasticTypeId
                    )
                }
            }
            is ExerciseIntent.NewGymnasticCreate -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(
                        sheetHistory = state.sheetHistory.add(
                            sheetData = BottomSheetData.ShowCreateNewGymnastic
                        )
                    )
                }
            }
            is ExerciseIntent.NewGymnasticCreated -> {
                viewModelScope.launch {
                    exerciseRepository.addGymnasticType(intent.name).fold(
                        onError = {
                            // error
                        },
                        onSuccess = { allGymnastics ->
                            internal.updateForState<InternalExerciseState.Content> { state ->
                                refreshBottomSheet(
                                    state = state.copy(
                                        sheetHistory = state.sheetHistory
                                            .removeLast(),
                                        allGymnastics = allGymnastics
                                    )
                                )
                            }
                        }
                    )
                }
            }
            is ExerciseIntent.NewSetClick -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(
                        sheetHistory = state.sheetHistory.add(
                            sheetData = BottomSheetData.ShowAddNewSet(
                                exerciseGymnasticId = intent.exerciseGymnasticId,
                                measurements = state.allMeasurements
                            )
                        )
                    )
                }
            }
            is ExerciseIntent.NewSetCreated -> {
                internal.runForState<InternalExerciseState.Content> { state ->
                    addNewSetTo(
                        state = state.copy(sheetHistory = state.sheetHistory.removeLast()),
                        exerciseGymnasticId = intent.exerciseGymnasticId,
                        count = intent.count,
                        measurementId = intent.measurementId,
                        measurementCount = intent.measurementCount
                    )
                }
            }
            is ExerciseIntent.NewSetCancel -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(sheetHistory = state.sheetHistory.removeLast())
                }
            }
            is ExerciseIntent.NewMeasurementCreateClick -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(
                        sheetHistory = state.sheetHistory.add(
                            sheetData = BottomSheetData.ShowCreateNewMeasurement
                        )
                    )
                }
            }
            is ExerciseIntent.NewMeasurementCreated -> {
                viewModelScope.launch {
                    exerciseRepository.addMeasurementType(intent.name).fold(
                        onError = {
                            // error
                        },
                        onSuccess = { allMeasurements ->
                            internal.updateForState<InternalExerciseState.Content> { state ->
                                refreshBottomSheet(
                                    state = state.copy(
                                        sheetHistory = state.sheetHistory.removeLast(),
                                        allMeasurements = allMeasurements
                                    )
                                )
                            }
                        }
                    )
                }
            }
            is ExerciseIntent.NewMeasurementCreateCancel -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(sheetHistory = state.sheetHistory.removeLast())
                }
            }
            is ExerciseIntent.DeleteGymnasticClick -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(
                        sheetHistory = state.sheetHistory.add(
                            BottomSheetData.ShowDelete(
                                exerciseGymnasticId = intent.exerciseGymnasticId
                            )
                        )
                    )
                }
            }
            is ExerciseIntent.DeleteGymnastic -> {
                deleteGymnastic(exerciseGymnasticId = intent.exerciseGymnasticId)
            }
            is ExerciseIntent.CancelDeleteGymnastic -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    state.copy(sheetHistory = state.sheetHistory.removeLast())
                }
            }
        }
    }

    private fun openExercise(id: String) {
        viewModelScope.launch {
            internal.update { InternalExerciseState.Loading }
            runForExercise { exerciseRepository.openExerciseBy(id) }
        }
    }

    private fun createExercise() {
        viewModelScope.launch {
            internal.update { InternalExerciseState.Loading }
            runForExercise { exerciseRepository.createExercise() }
        }
    }

    private fun addNewGymnastic(state: InternalExerciseState.Content, id: String) {
        viewModelScope.launch {
            internal.runForState<InternalExerciseState.Content> { internalState ->
                runForExercise(state) {
                    exerciseRepository.updateExercise(
                        UpdateExercise.AddGymnastic(
                            exerciseId = internalState.exercise.id,
                            gymnasticTypeId = id
                        )
                    )
                }
            }
        }
    }

    private fun addNewSetTo(state: InternalExerciseState.Content, exerciseGymnasticId: String, count: Int, measurementId: String, measurementCount: Float) {
        viewModelScope.launch {
            internal.runForState<InternalExerciseState.Content> { internalState ->
                runForExercise(state) {
                    exerciseRepository.updateExercise(
                        UpdateExercise.AddSetToGymnastic(
                            exerciseId = internalState.exercise.id,
                            exerciseGymnasticId = exerciseGymnasticId,
                            count = count,
                            measurementId = measurementId,
                            measurementCount = measurementCount
                        )
                    )
                }
            }
        }
    }

    private fun deleteGymnastic(exerciseGymnasticId: String) {
        viewModelScope.launch {
            internal.runForState<InternalExerciseState.Content> { state ->
                runForExercise(
                    state = state.copy(sheetHistory = state.sheetHistory.removeLast())
                ) {
                    exerciseRepository.deleteGymnasticFromExercise(
                        exerciseId = state.exercise.id,
                        exerciseGymnasticId = exerciseGymnasticId
                    )
                }
            }
        }
    }

    private suspend inline fun runForExercise(state: InternalExerciseState.Content? = null, block: () -> ExerciseResultError<DomainExercise>) {
        chainOfThree(
            first = block,
            second = { exerciseRepository.getGymnasticTypes() },
            third = { exerciseRepository.getMeasurementTypes() },
            onError = {
                // error
            },
            onSuccess = { newExercise, allGymnastics, allMeasurements ->
                internal.update {
                    state?.copy(
                        exercise = newExercise,
                        allGymnastics = allGymnastics,
                        allMeasurements = allMeasurements
                    ) ?: InternalExerciseState.Content(
                        exercise = newExercise,
                        allGymnastics = allGymnastics,
                        allMeasurements = allMeasurements
                    )
                }
            }
        )
    }

    private fun refreshBottomSheet(state: InternalExerciseState.Content): InternalExerciseState.Content {
        return state.copy(
            sheetHistory = state.sheetHistory.refresh { data ->
                when (data) {
                    is BottomSheetData.ShowAddNewSet -> BottomSheetData.ShowAddNewSet(data.exerciseGymnasticId, state.allMeasurements)
                    is BottomSheetData.ShowAddGymnastic -> BottomSheetData.ShowAddGymnastic(state.allGymnastics)
                    else -> data
                }
            }
        )
    }

    private fun mapInternalState(state: InternalExerciseState): ExerciseState {
        return when (state) {
            is InternalExerciseState.Loading -> ExerciseState.Loading
            is InternalExerciseState.Content -> ExerciseState.Content(
                date = state.exercise.date,
                updateAt = state.exercise.updateAt,
                gymnastics = state.exercise.gymnastics.map { gymnastic ->
                    ExerciseState.Content.UiGymnastic(
                        id = gymnastic.id,
                        name = gymnastic.name,
                        sets = gymnastic.reps.map { rep ->
                            ExerciseState.Content.UiSet(
                                measurement = rep.measurementName,
                                measurementCount = rep.measurementCount,
                                count = rep.count
                            )
                        }
                    )
                },
                sheetHistory = state.sheetHistory
            )
        }
    }
}