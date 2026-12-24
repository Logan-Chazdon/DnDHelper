package ui.accounts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window
import org.koin.core.component.KoinComponent
import services.ApiUrl

@Composable
actual fun rememberSignInManager(): SignInManager {
    return remember {
        SignInManager()
    }
}

actual class SignInManager() : KoinComponent {
    actual fun requestSignIn() {
        window.location.href = "https://$ApiUrl:8080/login"
    }
}