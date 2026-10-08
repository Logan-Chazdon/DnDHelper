package ui.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color


internal fun PreferencesScope.rightAlignedPreferenceButton(
    text: String,
    onClick : () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color? = null
) {
    preferenceContainer {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onClick,
                modifier = modifier
            ) {
                Text(
                    text = text,
                    color = textColor ?: Color.Unspecified,
                )
            }
        }
    }
}