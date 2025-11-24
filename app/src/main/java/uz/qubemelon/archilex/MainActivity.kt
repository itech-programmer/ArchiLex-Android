package uz.qubemelon.archilex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import uz.qubemelon.archilex.ui.screen.MainScreen
import dagger.hilt.android.AndroidEntryPoint
import uz.qubemelon.archilex.ui.theme.ArchiLexTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArchiLexTheme {
                MainScreen()
            }
        }
    }
}
