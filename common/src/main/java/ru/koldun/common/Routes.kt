package ru.koldun.common

import kotlinx.serialization.Serializable

interface NavigationRoute
@Serializable
data object Main: NavigationRoute

@Serializable
data class Exercise(
    val exerciseId: String? = null
): NavigationRoute