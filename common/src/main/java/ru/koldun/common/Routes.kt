package ru.koldun.common

import kotlinx.serialization.Serializable

interface NavigationRoute
@Serializable
data object Main: NavigationRoute