package ui.preferences

import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState

@Composable
fun LogoutConfirmationDialog(
    isOpen: MutableState<Boolean>,
    onLogOut: () -> Unit
) {
    if(isOpen.value) {
        AlertDialog(
            onDismissRequest = { isOpen.value = false},
            confirmButton = {
                Button(
                    onClick = onLogOut,
                    content = {
                        Text(text = "SIGN OUT")
                    }
                )

            },
            dismissButton = {
                Button(
                    onClick = { isOpen.value = false },
                    content = {
                        Text("CANCEL")
                    }
                )
            },
            title = {
                Text(
                    text = "Sign Out",
                    style = MaterialTheme.typography.h5
                )
            },
            text = {
                Text("Would you like to sign out of your account?")
            },
        )
    }
}