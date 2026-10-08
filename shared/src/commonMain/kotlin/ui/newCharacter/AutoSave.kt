package ui.newCharacter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.navigation.NavController
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import ui.platformSpecific.IO
import ui.preferences.SettingsViewModel


@OptIn(DelicateCoroutinesApi::class)
@Composable
fun AutoSave(
    name: String,
    onSave: suspend (MutableState<Int>) -> Unit,
    navController: NavController,
    saveRegardless: Boolean = false,
    settingsViewModel: SettingsViewModel = koinViewModel<SettingsViewModel>()
) {
    if (settingsViewModel.userSettings.value.autoSave || saveRegardless) {
        DisposableEffect(true) {
            val id = mutableStateOf(-1)
            val listener =
                NavController.OnDestinationChangedListener { _, destination, _ ->
                    GlobalScope.launch(Dispatchers.IO) {
                        if (destination.route?.contains(name) != true) {
                            onSave(id)
                        }
                    }
                }
            navController.addOnDestinationChangedListener(listener)
            onDispose {
                navController.removeOnDestinationChangedListener(listener)
            }
        }
    }
}