package com.atrx07.cordbridge.data

import com.atrx07.cordbridge.model.Preset

val defaultPresets = listOf(
    Preset(
        id = "coding",
        name = "Coding",
        details = "Building ATRX systems",
        state = "Writing Kotlin",
        largeImageKey = "coding",
        largeImageText = "Coding"
    ),
    Preset(
        id = "music",
        name = "Music Production",
        details = "Producing new sounds",
        state = "Arranging a session",
        largeImageKey = "music",
        largeImageText = "Music Production"
    ),
    Preset(
        id = "terminal",
        name = "Terminal",
        details = "Working in the terminal",
        state = "Running commands",
        largeImageKey = "terminal",
        largeImageText = "Terminal"
    ),
    Preset(
        id = "idle",
        name = "Idle",
        details = "Taking a short pause",
        state = "Still online",
        largeImageKey = "idle",
        largeImageText = "Idle"
    ),
    Preset(
        id = "github",
        name = "GitHub",
        details = "Reviewing repositories",
        state = "Shipping changes",
        largeImageKey = "github",
        largeImageText = "GitHub"
    )
)
