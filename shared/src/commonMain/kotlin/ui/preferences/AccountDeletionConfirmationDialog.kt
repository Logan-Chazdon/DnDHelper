package ui.preferences

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color


@Composable
fun AccountDeletionConfirmationDialog(
    isOpen: MutableState<Boolean>,
    onDelete: () -> Unit
) {
    val textFieldState = remember { TextFieldState() }
    val requiredTextFieldString = "DELETE"


    if(isOpen.value) {
        AlertDialog(
            onDismissRequest = { isOpen.value = false},
            confirmButton = {
                Button(
                    onClick = onDelete,
                    enabled = requiredTextFieldString == textFieldState.text,
                    content = {
                        Text(text = "DELETE", color = Color.Red)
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
                    text = "Delete Account",
                    style = MaterialTheme.typography.h5
                )
            },
            text = {
                Column {
                    Text(
                        text = "Type $requiredTextFieldString below and press the delete button to permanently delete your account."
                    )

                    OutlinedTextField(
                        state = textFieldState,
                    )
                }
            },
        )
    }
}