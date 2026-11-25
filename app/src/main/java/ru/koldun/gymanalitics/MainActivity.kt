package ru.koldun.gymanalitics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ru.koldun.ui_components.ui.theme.GymAnaliticsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymAnaliticsTheme {
                Navigation()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityContentPreview() {
    GymAnaliticsTheme {
        Navigation()
    }
}