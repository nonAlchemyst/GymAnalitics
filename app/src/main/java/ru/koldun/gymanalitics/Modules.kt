package ru.koldun.gymanalitics

import ru.koldun.local.localModule
import ru.koldun.common.commonModule
import ru.koldun.domain.domainModule
import ru.koldun.main.mainFeatureModule
import ru.koldun.exercise.exerciseModule

val modules = listOf(
    mainFeatureModule,
    exerciseModule,
    commonModule,
    localModule,
    domainModule
)