package com.atrx07.cordbridge.model

data class Preset(
    val id: String,
    val name: String,
    val details: String,
    val state: String,
    val largeImageKey: String,
    val largeImageText: String,
    val smallImageKey: String = "atrx",
    val smallImageText: String = "ATRX Presence"
)
