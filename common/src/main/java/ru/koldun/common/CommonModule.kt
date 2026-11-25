package ru.koldun.common

import org.koin.dsl.module

val commonModule = module {
    single<CoroutineDispatcherProvider> {
        CoroutineDispatcherProvider()
    }
}