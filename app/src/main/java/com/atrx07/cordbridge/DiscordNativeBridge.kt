package com.atrx07.cordbridge

object DiscordNativeBridge {
    init {
        System.loadLibrary("atrx_discord_bridge")
    }

    external fun testNativeBridge(): String
    external fun initializeDiscordSdk(applicationId: String): String
    external fun startDiscordLogin(): String
    external fun connectDiscordSdk(): String
    external fun setTestRichPresence(): String
    external fun clearRichPresence(): String
    external fun runCallbacks(): String
}
