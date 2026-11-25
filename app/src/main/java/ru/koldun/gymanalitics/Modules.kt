package ru.koldun.gymanalitics

import ru.koldun.local.localModule
import ru.koldun.common.commonModule
import ru.koldun.main.mainFeatureModule

val modules = listOf(
    mainFeatureModule,
    commonModule,
    localModule
)