package com.atrx07.cordbridge

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.atrx07.cordbridge.data.PresetStore
import com.atrx07.cordbridge.ui.PresenceViewModel
import com.atrx07.cordbridge.ui.screens.HomeScreen
import com.atrx07.cordbridge.ui.theme.CordBridgeTheme
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.atrx07.cordbridge.service.PresenceService

class MainActivity : ComponentActivity() {

    private val viewModel: PresenceViewModel by viewModels {
        PresenceViewModel.Factory(PresetStore(applicationContext))
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            PresenceService.start(this)
        } else {
            Toast.makeText(this, "Notification permission is required for background presence.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIntent(intent)

        setContent {
            CordBridgeTheme(darkTheme = true, dynamicColor = false) {
                HomeScreen(
                    viewModel = viewModel,
                    onApplyClick = { startPresenceService() },
                    onClearClick = { stopPresenceService() }
                )
            }
        }
    }

    private fun startPresenceService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> {
                    PresenceService.start(this)
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // In a real app, explain why we need this before asking
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            PresenceService.start(this)
        }
    }

    private fun stopPresenceService() {
        PresenceService.stop(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "discord-${BuildConfig.DISCORD_APPLICATION_ID}") {
            // For now we just parse the deep link.
            // When we do SDK integration, this will be passed to the Native SDK.
            val parsed = parseDeepLink(data)
            
            // Clear the intent data so it's not re-processed on configuration changes
            setIntent(intent.apply { setData(null) })
        }
    }
}

internal fun parseDeepLink(uri: Uri): String = parseDeepLinkUriString(uri.toString())

internal fun parseDeepLinkUriString(uriString: String): String {
    val queryStart = uriString.indexOf('?')
    val queryParams = if (queryStart != -1 && queryStart < uriString.length - 1) {
        uriString.substring(queryStart + 1)
            .split('&')
            .mapNotNull { pair ->
                val eq = pair.indexOf('=')
                if (eq != -1) {
                    val key = pair.substring(0, eq)
                    val rawValue = pair.substring(eq + 1)
                    val value = runCatching {
                        java.net.URLDecoder.decode(rawValue, "UTF-8")
                    }.getOrDefault(rawValue)
                    key to value
                } else {
                    pair to ""
                }
            }.toMap()
    } else emptyMap()

    val code = queryParams["code"]
    val state = queryParams["state"]
    val error = queryParams["error"]
    val errorDescription = queryParams["error_description"]

    return when {
        error != null -> {
            val msg = errorDescription ?: error
            """{"ok":false,"code":"auth_error","uri":"${uriString.escapeJson()}","error":"${error.escapeJson()}","message":"${msg.escapeJson()}"}"""
        }
        code != null -> {
            """{"ok":true,"code":"auth_code_received","uri":"${uriString.escapeJson()}","auth_code":"${code.escapeJson()}","state":"${(state ?: "").escapeJson()}"}"""
        }
        else -> {
            """{"ok":true,"code":"deep_link_received","uri":"${uriString.escapeJson()}"}"""
        }
    }
}

internal fun String.escapeJson(): String =
    replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
