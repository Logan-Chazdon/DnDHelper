package ui.preferences

import androidx.navigation.NavHostController
import kotlinx.browser.window

actual fun navigateToRoot(navController: NavHostController?) {
    window.location.reload()
}