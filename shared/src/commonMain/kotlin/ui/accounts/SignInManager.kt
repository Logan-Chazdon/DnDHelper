package ui.accounts

import androidx.compose.runtime.Composable
import org.koin.core.component.KoinComponent

expect class SignInManager : KoinComponent {
    fun requestSignIn()
}

@Composable
expect fun rememberSignInManager() : SignInManager