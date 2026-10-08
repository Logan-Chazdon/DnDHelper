package ui.accounts

import org.koin.core.component.KoinComponent

expect class SignInManager() : KoinComponent {
    fun requestSignIn()
}