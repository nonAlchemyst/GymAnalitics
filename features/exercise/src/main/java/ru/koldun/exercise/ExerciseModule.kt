package ru.koldun.exercise

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val exerciseModule = module {
    viewModelOf(::ExerciseViewModel)
}