package ru.koldun.exercise

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.koldun.common.BaseViewModel
import ru.koldun.common.Exercise
import ru.koldun.common.InternalStateHolder
import ru.koldun.domain.Either.Companion.chainOfThree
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
                            sheetData = BottomSheetData.ShowAddNewRep(
                                exerciseGymnasticId = intent.exerciseGymnasticId,
                                measurements = state.allMeasurements
                            )
                        )
                    )
                }
            }
            is ExerciseIntent.RepClick -> {
                internal.updateForState<InternalExerciseState.Content> { state ->
                    val rep = state.exercise.gymnastics.find {
                        it.id == intent.exerciseGymnasticId
                    }?.reps?.find {
                        it.id == intent.repId
                    }

                    val repMeasurement = rep?.let {
                        state.allMeasurements.find { it.id == rep.measurementId }
                    }

                    if (rep != null && repMeasurement != null) {
                        state.copy(
                            sheetHistory = state.sheetHistory.add(
                                sheetData = BottomSheetData.ShowEditRep(
                                    exerciseGymnasticId = intent.exerciseGymnasticId,
                                    repId = rep.id,
                                    repCount = rep.count,
                                    repMeasurement = repMeasurement,
                                    repMeasurementCount = rep.measurementCount,
                                    measurements = state.allMeasurements
                                )
                            )
                        )
                    } else {
                        // error
                        state
                    }
                }
            }
            is ExerciseIntent.RepEdited -> {
                internal.runForState<InternalExerciseState.Content> { state ->
                    editRep(
                        state = state.copy(sheetHistory = state.sheetHistory.removeLast()),
                        exerciseGymnasticId = intent.exerciseGymnasticId,
                        repId = intent.repId,
                        newCount = intent.newRepCount,
                        newMeasurementId = intent.newRepMeasurementId,
                        newMeasurementCount = intent.newRepMeasurementCount
                    )
                }
            }
            is ExerciseIntent.NewSetCreated -> {
                internal.runForState<InternalExerciseState.Content> { state ->
                    addNewRepTo(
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

    private fun addNewRepTo(state: InternalExerciseState.Content, exerciseGymnasticId: String, count: Int, measurementId: String, measurementCount: Float) {
        viewModelScope.launch {
            internal.runForState<InternalExerciseState.Content> { internalState ->
                runForExercise(state) {
                    exerciseRepository.updateExercise(
                        UpdateExercise.AddRepToGymnastic(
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

    private fun editRep(
        state: InternalExerciseState.Content,
        exerciseGymnasticId: String,
        repId: String,
        newCount: Int,
        newMeasurementId: String,
        newMeasurementCount: Float
    ) {
        viewModelScope.launch {
            internal.runForState<InternalExerciseState.Content> { internalState ->
                runForExercise(state) {
                    exerciseRepository.updateExercise(
                        UpdateExercise.EditRepInGymnastic(
                            exerciseId = internalState.exercise.id,
                            exerciseGymnasticId = exerciseGymnasticId,
                            repId = repId,
                            newCount = newCount,
                            newMeasurementId = newMeasurementId,
                            newMeasurementCount = newMeasurementCount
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
                    is BottomSheetData.ShowAddNewRep -> BottomSheetData.ShowAddNewRep(data.exerciseGymnasticId, state.allMeasurements)
                    is BottomSheetData.ShowAddGymnastic -> BottomSheetData.ShowAddGymnastic(state.allGymnastics)
                    is BottomSheetData.ShowEditRep -> BottomSheetData.ShowEditRep(
                        exerciseGymnasticId = data.exerciseGymnasticId,
                        repId = data.repId,
                        repCount = data.repCount,
                        repMeasurement = data.repMeasurement,
                        repMeasurementCount = data.repMeasurementCount,
                        measurements = state.allMeasurements
                    )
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
                        reps = gymnastic.reps.map { rep ->
                            ExerciseState.Content.UiRep(
                                id = rep.id,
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