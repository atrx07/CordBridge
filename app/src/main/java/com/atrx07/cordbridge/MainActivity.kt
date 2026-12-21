package com.atrx07.cordbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atrx07.cordbridge.ui.theme.CordBridgeTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private const val ACTION_TEST = "test"
private const val ACTION_INITIALIZE = "initialize"
private const val ACTION_LOGIN = "login"
private const val ACTION_CONNECT = "connect"
private const val ACTION_SET_PRESENCE = "set_presence"
private const val ACTION_CLEAR_PRESENCE = "clear_presence"
private const val ACTION_RUN_CALLBACKS = "run_callbacks"

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

private data class DebugAction(
    val id: String,
    val label: String,
    val isPrimary: Boolean = false
)

private val debugActions = listOf(
    DebugAction(ACTION_TEST, "Test native bridge", isPrimary = true),
    DebugAction(ACTION_INITIALIZE, "Initialize Discord SDK"),
    DebugAction(ACTION_LOGIN, "Start Discord login"),
    DebugAction(ACTION_CONNECT, "Connect SDK"),
    DebugAction(ACTION_SET_PRESENCE, "Set test presence"),
    DebugAction(ACTION_CLEAR_PRESENCE, "Clear presence"),
    DebugAction(ACTION_RUN_CALLBACKS, "Run callbacks")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CordBridgeTheme(darkTheme = true, dynamicColor = false) {
                val logLines = remember {
                    mutableStateListOf(
                        "Ready. Discord Application ID: ${BuildConfig.DISCORD_APPLICATION_ID}"
                    )
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DebugBridgeScreen(
                        contentPadding = innerPadding,
                        logLines = logLines,
                        onRunAction = { action ->
                            val result = runCatching { runBridgeAction(action.id) }
                                .getOrElse { throwableToJson(it) }
                            logLines.add(0, "${timestamp()}  ${action.label}\n$result")
                        },
                        onClearLog = { logLines.clear() }
                    )
                }
            }
        }
    }
}

@Composable
private fun DebugBridgeScreen(
    contentPadding: PaddingValues,
    logLines: List<String>,
    onRunAction: (DebugAction) -> Unit,
    onClearLog: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Header()

        ActionButtons(
            actions = debugActions,
            onRunAction = onRunAction
        )

        HorizontalDivider()

        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bridge log",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Raw JSON returned from Kotlin/JNI/C++ calls.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            OutlinedButton(onClick = onClearLog) {
                Text("Clear")
            }
        }

        LogOutput(
            text = if (logLines.isEmpty()) {
                "No log entries."
            } else {
                logLines.joinToString(separator = "\n\n")
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "CordBridge",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Discord Social SDK feasibility spike",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Application ID ${BuildConfig.DISCORD_APPLICATION_ID}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun ActionButtons(
    actions: List<DebugAction>,
    onRunAction: (DebugAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        actions.forEach { action ->
            if (action.isPrimary) {
                Button(
                    onClick = { onRunAction(action) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text(action.label)
                }
            } else {
                OutlinedButton(
                    onClick = { onRunAction(action) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text(action.label)
                }
            }
        }
    }
}

@Composable
private fun LogOutput(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        SelectionContainer {
            Text(
                text = text,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

private fun runBridgeAction(actionId: String): String {
    return when (actionId) {
        ACTION_TEST -> DiscordNativeBridge.testNativeBridge()
        ACTION_INITIALIZE -> DiscordNativeBridge.initializeDiscordSdk(BuildConfig.DISCORD_APPLICATION_ID)
        ACTION_LOGIN -> DiscordNativeBridge.startDiscordLogin()
        ACTION_CONNECT -> DiscordNativeBridge.connectDiscordSdk()
        ACTION_SET_PRESENCE -> DiscordNativeBridge.setTestRichPresence()
        ACTION_CLEAR_PRESENCE -> DiscordNativeBridge.clearRichPresence()
        ACTION_RUN_CALLBACKS -> DiscordNativeBridge.runCallbacks()
        else -> """{"ok":false,"code":"unknown_action","message":"Unknown debug action."}"""
    }
}

private fun throwableToJson(throwable: Throwable): String {
    val message = throwable.message ?: throwable::class.java.simpleName
    return """{"ok":false,"code":"bridge_exception","message":"${message.escapeJson()}"}"""
}

private fun String.escapeJson(): String =
    replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

private fun timestamp(): String = LocalTime.now().format(timeFormatter)

@Preview(showBackground = true)
@Composable
private fun DebugBridgeScreenPreview() {
    CordBridgeTheme(darkTheme = true, dynamicColor = false) {
        DebugBridgeScreen(
            contentPadding = PaddingValues(0.dp),
            logLines = listOf(
                "Ready. Discord Application ID: 1542825640648577048",
                """12:00:00  Test native bridge
{"ok":true,"code":"native_bridge_ready","message":"Kotlin reached the atrx_discord_bridge native library."}"""
            ),
            onRunAction = {},
            onClearLog = {}
        )
    }
}
