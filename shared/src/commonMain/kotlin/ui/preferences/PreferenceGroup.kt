package ui.preferences

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun PreferenceGroup(name: String, content: PreferencesScope.() -> Unit) {
    Column {
        Text(
            text = name,
            color = MaterialTheme.colors.primary,
            fontStyle = MaterialTheme.typography.h6.fontStyle,
            modifier = Modifier.padding(bottom = 4.dp, start = 12.dp, top = 4.dp)
        )


        val displayContent = mutableListOf<@Composable () -> Unit>()
        val scope = object : PreferencesScope {
            override fun addItem(item: @Composable (() -> Unit)) {
                displayContent.add(item)
            }
        }

        content.invoke(scope)

        displayContent.forEachIndexed { index, preference ->
            key(index) {
                preference()
            }

            if (index != displayContent.lastIndex) {
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp),
                    color = MaterialTheme.colors.onBackground.copy(alpha = 0.25f)
                )
            }
        }
    }
}
