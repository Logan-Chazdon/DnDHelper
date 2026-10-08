package ui.accounts

import kotlinx.browser.window
import org.koin.core.component.KoinComponent
import services.ApiUrl

actual class SignInManager actual constructor() : KoinComponent {
    actual fun requestSignIn() {
        window.location.href = "https://$ApiUrl:8080/login"
    }
}