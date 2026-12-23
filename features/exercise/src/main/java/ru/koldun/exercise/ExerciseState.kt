package ru.koldun.exercise

import ru.koldun.common.State
import ru.koldun.domain.entity.GymnasticType
import ru.koldun.domain.entity.MeasurementType
import ru.koldun.domain.entity.Exercise

sealed class ExerciseState: State {
    data object Loading: ExerciseState()

    data class Content(
        val date: Long,
        val updateAt: Long,
        val gymnastics: List<UiGymnastic>,
        val sheetHistory: BottomSheetHistory = BottomSheetHistory()
    ): ExerciseState() {
        data class UiGymnastic(
            val id: String,
            val name: String,
            val reps: List<UiRep>
        )

        data class UiRep(
            val id: String,
            val measurement: String,
            val measurementCount: Float,
            val count: Int
        )
    }
}

sealed class InternalExerciseState: State {
    data object Loading: InternalExerciseState()

    data class Content(
        val exercise: Exercise,
        val allGymnastics: List<GymnasticType>,
        val allMeasurements: List<MeasurementType>,
        val sheetHistory: BottomSheetHistory = BottomSheetHistory()
    ): InternalExerciseState()
}

sealed class BottomSheetData {
    data class ShowAddGymnastic(
        val gymnastics: List<GymnasticType>
    ): BottomSheetData()

    data class ShowAddNewRep(
        val exerciseGymnasticId: String,
        val measurements: List<MeasurementType>
    ): BottomSheetData()

    data class ShowEditRep(
        val exerciseGymnasticId: String,
        val repId: String,
        val repCount: Int,
        val repMeasurement: MeasurementType,
        val repMeasurementCount: Float,
        val measurements: List<MeasurementType>
    ): BottomSheetData()

    data object ShowCreateNewGymnastic: BottomSheetData()

    data object ShowCreateNewMeasurement: BottomSheetData()

    data class ShowDelete(
        val exerciseGymnasticId: String
    ): BottomSheetData()
}

class BottomSheetHistory(
    private val history: MutableList<BottomSheetData> = mutableListOf()
) {
    fun getLast(): BottomSheetData? = history.lastOrNull()

    fun removeLast(): BottomSheetHistory {
        history.removeLastOrNull()
        return BottomSheetHistory(history)
    }

    fun add(sheetData: BottomSheetData): BottomSheetHistory {
        history.add(sheetData)
        return BottomSheetHistory(history)
    }

    fun refresh(block: (BottomSheetData) -> BottomSheetData): BottomSheetHistory {
        return BottomSheetHistory(history.map { block(it) }.toMutableList())
    }
}