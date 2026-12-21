package com.atrx07.cordbridge

import android.util.Log

object DiscordNativeBridge {
    private const val TAG = "DiscordNativeBridge"

    val isLibraryLoaded: Boolean

    init {
        isLibraryLoaded = try {
            System.loadLibrary("atrx_discord_bridge")
            true
        } catch (e: UnsatisfiedLinkError) {
            Log.e(TAG, "Failed to load atrx_discord_bridge native library", e)
            false
        }
    }

    private fun checkLoaded(): String? {
        if (!isLibraryLoaded) {
            return """{"ok":false,"code":"native_library_not_loaded","message":"Native library atrx_discord_bridge could not be loaded."}"""
        }
        return null
    }

    fun testBridge(): String = checkLoaded() ?: testNativeBridge()
    fun initialize(applicationId: String): String = checkLoaded() ?: initializeDiscordSdk(applicationId)
    fun startLogin(): String = checkLoaded() ?: startDiscordLogin()
    fun connect(): String = checkLoaded() ?: connectDiscordSdk()
    fun setTestPresence(): String = checkLoaded() ?: setTestRichPresence()
    fun clearPresence(): String = checkLoaded() ?: clearRichPresence()
    fun callbacks(): String = checkLoaded() ?: runCallbacks()

    external fun testNativeBridge(): String
    external fun initializeDiscordSdk(applicationId: String): String
    external fun startDiscordLogin(): String
    external fun connectDiscordSdk(): String
    external fun setTestRichPresence(): String
    external fun clearRichPresence(): String
    external fun runCallbacks(): String
}
