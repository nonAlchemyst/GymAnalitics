package ru.koldun.ui_components.components.bottom_sheet_layout

import android.util.Log
import androidx.annotation.IntRange
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.koldun.ui_components.ui.theme.Gray46494C
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme

@Composable
fun BottomSheetLayoutDialog(
    modifier: Modifier = Modifier,
    animationSpec: AnimationSpec<Float> = tween(),
    @IntRange(from = 0, to = 100) percentsFillScreen: Int = 100,
    pinHeader: Boolean = false,
    onDismissDialog: () -> Unit,
    header: (@Composable () -> Unit)? = { DefaultHeader() },
    content: @Composable RunHideDialog.() -> Unit
) {
    val contentLambda = remember { mutableStateOf<BottomSheetLayoutAnimator?>(null) }
    val lambdaBlock = remember { mutableStateOf<(() -> Unit)?>(null) }
    val lambda = remember(contentLambda) {
        object : RunHideDialog {
            override fun runAndHide(block: () -> Unit) {
                contentLambda.value?.let {
                    it.animateTo(BottomSheetLayoutState.Low)
                    lambdaBlock.value = block
                }
            }

            override fun hide() {
                contentLambda.value?.animateTo(BottomSheetLayoutState.Low)
            }
        }
    }

    Dialog(
        onDismissRequest = {
            contentLambda.value?.animateTo(BottomSheetLayoutState.Low)
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        val state = rememberBottomSheetStateHolder(BottomSheetLayoutState.High)

        BottomSheetLayout(
            modifier = modifier
                .clipToBounds(),
            state = state,
            animationSpec = animationSpec,
            pinHeader = pinHeader,
            percentsFillScreen = percentsFillScreen,
            header = header,
            content = {
                LaunchedEffect(this) {
                    contentLambda.value = this@BottomSheetLayout
                }
                content(lambda)
            }
        )

        LaunchedEffect(state.state.value) {
            if (state.state.value == BottomSheetLayoutState.Low) {
                val localBlock = lambdaBlock.value

                if (localBlock != null) {
                    localBlock.invoke()
                    lambdaBlock.value = null
                } else {
                    onDismissDialog()
                }
            }
        }
    }
}

@Composable
private fun DefaultHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(height = 2.dp, width = 32.dp)
                .background(Gray46494C)
        )
    }
}

@Preview
@Composable
private fun DefaultHeaderPreview() {
    GymAnaliticsTheme {
        DefaultHeader()
    }
}

@Preview
@Composable
private fun BottomSheetLayoutDialogPreview() {
    GymAnaliticsTheme {
        BottomSheetLayoutDialog(
            modifier = Modifier
                .fillMaxSize(),
            animationSpec = tween(500),
            onDismissDialog = {
                Log.d("BottomSheetLayoutDialog", "dialog dismissed")
            },
            header = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(Color.Blue)
                )
            },
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(500.dp)
                        .background(Color.White),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Button(
                        colors = ButtonColors(
                            containerColor = Color.Black,
                            contentColor = Color.Transparent,
                            disabledContainerColor = Color.Black,
                            disabledContentColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        onClick = { runAndHide { Log.d("BottomSheetLayoutDialog", "block") } }
                    ) {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            text = "Hide",
                            color = Color.White
                        )
                    }
                }
            }
        )
    }
}

interface RunHideDialog {
    fun runAndHide(block: () -> Unit)
    fun hide()
}