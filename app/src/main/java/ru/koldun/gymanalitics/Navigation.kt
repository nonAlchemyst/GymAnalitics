package ru.koldun.gymanalitics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.koin.compose.viewmodel.koinViewModel
import ru.koldun.common.BaseViewModel
import ru.koldun.common.Exercise
import ru.koldun.common.Main
import ru.koldun.common.NavigationRoute
import ru.koldun.exercise.ExerciseScreen
import ru.koldun.exercise.ExerciseViewModel
import ru.koldun.main.MainScreen
import ru.koldun.main.MainViewModel

@Composable
fun Navigation() {
    val controller = rememberNavController()

    NavHost(
        navController = controller,
        startDestination = Main
    ) {
        viewModelComposable<MainViewModel, Main>(
            controller
        ) { viewModel ->
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            MainScreen(
                handleIntent = viewModel::handleIntent,
                state = state
            )
        }

        viewModelComposable<ExerciseViewModel, Exercise>(
            controller
        ) { viewModel ->
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            ExerciseScreen(
                handleIntent = viewModel::handleIntent,
                state = state
            )
        }
    }
}

inline fun <reified VM: BaseViewModel<*, *, R>, reified R: NavigationRoute> NavGraphBuilder.viewModelComposable(
    navHostController: NavHostController,
    noinline block: @Composable (viewModel: VM) -> Unit
) {
    composable<R> { navBackStackEntry ->
        val viewModel = koinViewModel<VM>()
        val route = navBackStackEntry.toRoute<R>()

        LaunchedEffect(route) {
            viewModel.initialize(route)
        }

        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getNavigationState().collect {
                    navHostController.navigate(it)
                }
            }
        }

        block(viewModel)
    }
}