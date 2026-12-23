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
    protected val initialState: S
): ViewModel() {
    private val navigationState = MutableSharedFlow<NavigationRoute>(replay = 0)
    protected val mutableUiState = MutableStateFlow(initialState)
    open val uiState: StateFlow<S> = mutableUiState.asStateFlow()

    val tag = this.javaClass.simpleName

    protected fun navigate(to: NavigationRoute) {
        viewModelScope.launch { navigationState.emit(to) }
    }

    protected inline fun <reified State: S> updateForState(block: (State) -> State) {
        val state = mutableUiState.value
        if (state is State) {
            mutableUiState.update { block(state) }
        }
    }

    protected inline fun <reified State: S> runForState(block: (State) -> Unit) {
        val state = mutableUiState.value
        if (state is State) {
            block(state)
        }
    }

    open fun initialize(route: R) {}

    abstract fun handleIntent(intent: I)

    fun getNavigationState(): SharedFlow<NavigationRoute> = navigationState.asSharedFlow()
}

class InternalStateHolder<T>(initial: T) {
    private val _flow = MutableStateFlow(initial)
    val state: StateFlow<T> = _flow.asStateFlow()
    val value: T get() = _flow.value

    fun update(reducer: (T) -> T) { _flow.update(reducer) }

    inline fun <reified State: T> runForState(block: (State) -> Unit) {
        val state = value
        if (state is State) {
            block(state)
        }
    }

    inline fun <reified State: T> updateForState(noinline block: (State) -> State) {
        val state = value
        if (state is State) {
            update { block(state) }
        }
    }
}

interface State
interface Intent