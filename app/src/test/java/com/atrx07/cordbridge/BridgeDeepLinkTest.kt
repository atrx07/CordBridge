package com.atrx07.cordbridge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeDeepLinkTest {

    @Test
    fun testParseDeepLink_withAuthCodeAndState() {
        val uri = "discord-1542825640648577048:/authorize/callback?code=test_code_xyz&state=state_abc"
        val result = parseDeepLinkUriString(uri)

        assertTrue(result.contains(""""ok":true"""))
        assertTrue(result.contains(""""code":"auth_code_received""""))
        assertTrue(result.contains(""""auth_code":"test_code_xyz""""))
        assertTrue(result.contains(""""state":"state_abc""""))
    }

    @Test
    fun testParseDeepLink_withOAuthError() {
        val uri = "discord-1542825640648577048:/authorize/callback?error=access_denied&error_description=User+cancelled"
        val result = parseDeepLinkUriString(uri)

        assertTrue(result.contains(""""ok":false"""))
        assertTrue(result.contains(""""code":"auth_error""""))
        assertTrue(result.contains(""""error":"access_denied""""))
        assertTrue(result.contains(""""message":"User cancelled""""))
    }

    @Test
    fun testParseDeepLink_withoutParams() {
        val uri = "discord-1542825640648577048:/authorize/callback"
        val result = parseDeepLinkUriString(uri)

        assertTrue(result.contains(""""ok":true"""))
        assertTrue(result.contains(""""code":"deep_link_received""""))
    }

    @Test
    fun testParseDeepLink_withValuelessParams() {
        val uri = "discord-1542825640648577048:/authorize/callback?code=abc&state"
        val result = parseDeepLinkUriString(uri)

        assertTrue(result.contains(""""ok":true"""))
        assertTrue(result.contains(""""code":"auth_code_received""""))
        assertTrue(result.contains(""""auth_code":"abc""""))
        assertTrue(result.contains(""""state":"""""))
    }

    @Test
    fun testStringEscapeJson() {
        val raw = "Hello \"world\"\nwith\\path"
        val escaped = raw.escapeJson()

        assertEquals("""Hello \"world\"\nwith\\path""", escaped)
    }
}
