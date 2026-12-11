package ru.koldun.local.exercise

import ru.koldun.domain.entity.Exercise
import ru.koldun.local.gymanstic.ExerciseWithGymnasticsAndReps

class ExerciseMapper {
    operator fun invoke(exerciseWithGymnasticsAndReps: ExerciseWithGymnasticsAndReps): Exercise = with (exerciseWithGymnasticsAndReps) {
        Exercise(
            id = exercise.uuid,
            date = exercise.date,
            updateAt = exercise.updateAt,
            gymnastics = gymnastics.map { gymnastic ->
                Exercise.Gymnastic(
                    id = gymnastic.exerciseGymnastic.uuid,
                    name = gymnastic.gymnastic.name,
                    date = gymnastic.exerciseGymnastic.date,
                    reps = gymnastic.reps.map { rep ->
                        Exercise.Gymnastic.Rep(
                            id = rep.rep.uuid,
                            count = rep.rep.count,
                            measurementId = rep.measurement.uuid,
                            measurementName = rep.measurement.name,
                            measurementCount = rep.rep.measurementCount
                        )
                    }
                )
            }
        )
    }
}