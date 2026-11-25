package ru.koldun.main

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val mainFeatureModule = module {
    viewModelOf(::MainViewModel)
}