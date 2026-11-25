package ru.koldun.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class BaseViewModel<S: State, I: Intent, R: NavigationRoute>(
    initialState: S
): ViewModel() {
    private val navigationState = MutableSharedFlow<NavigationRoute>(replay = 0)
    protected val mutableUiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = mutableUiState.asStateFlow()

    protected fun navigate(to: NavigationRoute) {
        viewModelScope.launch { navigationState.emit(to) }
    }

    protected inline fun <reified State: S> updateForState(block: (State) -> State) {
        val state = mutableUiState.value
        if (state is State) {
            mutableUiState.update { block(state) }
        }
    }

    open fun initialize(route: R) {}

    abstract fun handleIntent(intent: I)

    fun getNavigationState(): SharedFlow<NavigationRoute> = navigationState.asSharedFlow()
}

interface State
interface Intent