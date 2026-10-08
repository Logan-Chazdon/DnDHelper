package ui.preferences

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.ButtonDefaults.buttonColors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ui.theme.noActionNeeded

internal fun <T : Enum<T>> PreferencesScope.tristatePreference(
    name: String,
    states: List<T>,
    active: T,
    activate: (T) -> Unit
) {
    preferenceContainer(
        name = name,
        horizontal = false
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            states.forEachIndexed { index: Int, state: T ->
                val endShape = MaterialTheme.shapes.small.copy(bottomStart = CornerSize(0.dp), topStart = CornerSize(0.dp))
                val middleShape = MaterialTheme.shapes.small.copy(CornerSize(0.dp))
                val startShape = MaterialTheme.shapes.small.copy(bottomEnd = CornerSize(0.dp), topEnd = CornerSize(0.dp))


                Button(
                    onClick = { activate(state) },
                    modifier = Modifier.weight(1f),
                    enabled = true,
                    colors = if (state == active)
                        buttonColors() else
                        buttonColors(backgroundColor = MaterialTheme.colors.noActionNeeded),
                    shape = when(index) {
                        0 -> startShape
                        2 -> endShape
                        else -> {middleShape}
                    },
                    elevation = ButtonDefaults.elevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        state.name
                    )
                }
            }
        }
    }
}