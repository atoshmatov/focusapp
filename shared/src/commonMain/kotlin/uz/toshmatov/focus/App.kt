package uz.toshmatov.focus

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration
import uz.toshmatov.focus.core.navigation.FocusMainApp
import uz.toshmatov.focus.di.appModule

@Composable
@Preview
fun App() {
    KoinApplication(
        configuration = koinConfiguration {
            modules(appModule)
        }
    ) {
        FocusMainApp()
    }
}
