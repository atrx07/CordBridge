package com.atrx07.cordbridge.model

enum class ConnectionState {
    NotInitialized,
    Initializing,
    Initialized,
    Authorizing,
    Authorized,
    Connecting,
    Connected,
    PresenceApplied,
    Failed,
    Unsupported
}

data class DiscordSdkState(
    val connectionState: ConnectionState = ConnectionState.NotInitialized,
    val hasApplicationId: Boolean = false,
    val isAuthenticated: Boolean = false,
    val activePresetId: String? = null,
    val timerStartedAtMillis: Long? = null,
    val lastError: String? = null,
    val lastNativeMessage: String? = null
)
