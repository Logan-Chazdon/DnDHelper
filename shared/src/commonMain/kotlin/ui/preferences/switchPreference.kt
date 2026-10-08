package ui.preferences

import androidx.compose.material.Switch

internal fun PreferencesScope.switchPreference(
    name: String,
    checked: Boolean,
    toggle: (Boolean) -> Unit,
) {
    preferenceContainer(
        name = name,
        horizontal = true
    ) {
        Switch(
            checked = checked,
            onCheckedChange = { toggle(it) },
            enabled = true,
        )
    }
}
