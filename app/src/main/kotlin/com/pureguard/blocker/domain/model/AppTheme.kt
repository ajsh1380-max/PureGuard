package com.pureguard.blocker.domain.model

enum class AppTheme(val id: String, val displayName: String) {
    DYNAMIC("dynamic", "Dynamic"),
    MIDNIGHT_OLED("midnight_oled", "Midnight OLED"),
    OCEAN_CALM("ocean_calm", "Ocean Calm"),
    WARM_LIGHT("warm_light", "Warm Light"),
    CRIMSON_GUARD("crimson_guard", "Crimson Guard"),
    FOREST_FOCUS("forest_focus", "Forest Focus");

    companion object {
        fun fromId(id: String?): AppTheme = entries.firstOrNull { it.id == id } ?: MIDNIGHT_OLED
    }
}
