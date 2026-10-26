package ui.homebrew

import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DoneButton(
    onClick : () -> Unit,
    modifier: Modifier = Modifier,
    buttonText: String = "DONE",
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(buttonText)
    }
}