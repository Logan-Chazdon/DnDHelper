package ui.preferences

import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal fun PreferencesScope.preferenceContainer(
    name: String? = null,
    horizontal: Boolean = true,
    content: @Composable () -> Unit
) {
    val modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp, start = 12.dp, end = 12.dp)

    addItem {
        val fullContent = @Composable {
            name?.let { text ->
                Text(
                    text = text
                )
            }

            content()
        }

        if (horizontal) {
            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                fullContent()
            }
        } else {
            Column(
                modifier = modifier
            ) {
                fullContent()
            }
        }
    }
}