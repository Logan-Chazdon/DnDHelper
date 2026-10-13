package ui.preferences

import androidx.navigation.NavHostController

actual fun navigateToRoot(navController: NavHostController?) {
    navController!!.navigate(route = "allCharactersView")
}