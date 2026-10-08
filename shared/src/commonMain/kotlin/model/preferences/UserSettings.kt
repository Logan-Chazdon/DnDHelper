package model.preferences


data class UserSettings(
    val displayMode: DisplayMode,
    val fullSizeCharacteristics: Boolean,
    val autoSave: Boolean,
) {
    companion object {
        fun getDefaultInstance() : UserSettings {
            return UserSettings(
                displayMode = DisplayMode.System,
                fullSizeCharacteristics = false,
                autoSave = true
            )
        }
    }
}