package ui.preferences

import Platform
import androidx.compose.foundation.layout.*
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import model.preferences.DisplayMode
import platform
import ui.accounts.GoogleSignInButton
import ui.settingsTopBar.SettingsTopBar


@Composable
fun PreferencesView(viewModel: SettingsViewModel, accountViewModel: AccountViewModel, navController: NavHostController) {
    Scaffold(
        topBar = { SettingsTopBar() },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding)
        ) {
            PreferenceGroups(viewModel, accountViewModel, navController)
        }
    }
}

@Composable
private fun PreferenceGroups(viewModel: SettingsViewModel, accountViewModel: AccountViewModel, navController: NavHostController) {
    val preferences = viewModel.userSettings.collectAsStateWithLifecycle()

    PreferenceGroup("Theme") {
        tristatePreference(
            name = "Display Mode",
            states = listOf(DisplayMode.System, DisplayMode.Dark, DisplayMode.Light),
            active = preferences.value.displayMode,
            activate = {
                viewModel.setDisplayMode(it)
            }
        )

        switchPreference(
            name = "Full size characteristics",
            checked = preferences.value.fullSizeCharacteristics,
            toggle = { enabled ->
                viewModel.setFullSizeCharacteristics(enabled = enabled)
            },
        )
    }

    PreferenceGroup("Character Creation") {
        switchPreference(
            name = "Auto Save",
            checked = preferences.value.autoSave,
            toggle = { enabled ->
                viewModel.setAutoSave(enabled)
            }
        )
    }

    // Account deletion confirmation dialog.
    val deleteDialogOpen = remember { mutableStateOf(false) }
    AccountDeletionConfirmationDialog(
        isOpen = deleteDialogOpen,
        onDelete = {
            accountViewModel.deleteAccount()
            navigateToRoot(navController)
        }
    )

    // Log out confirmation dialog.
    val logoutDialogOpen = remember { mutableStateOf(false) }
    LogoutConfirmationDialog(
        isOpen = logoutDialogOpen,
        onLogOut = {
            accountViewModel.logOut()
            navigateToRoot(navController)
        }
    )


    PreferenceGroup("Account") {
        when (platform) {
            is Platform.Android -> {
                // Sign in.
                preferenceContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        GoogleSignInButton()
                    }
                }
            }

            is Platform.Web -> {

            }
        }

        rightAlignedPreferenceButton(
            text = "Sign Out",
            onClick = {
                logoutDialogOpen.value = true
            },
        )


        rightAlignedPreferenceButton(
            text = "DELETE ACCOUNT",
            onClick = {
                deleteDialogOpen.value = true
            },
            textColor = Color.Red
        )
    }
}

internal interface PreferencesScope {
    fun addItem(item: @Composable () -> Unit)
}