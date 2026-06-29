package com.hyperflow.operator.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hyperflow.operator.BuildConfig
import com.hyperflow.operator.data.network.ConnectionState
import com.hyperflow.operator.ui.components.currentApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val app = currentApp()
    val viewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SettingsViewModel(app.settingsRepository, app.apiClientProvider) }
        },
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()

    var baseUrlField by remember(settings) { mutableStateOf(settings?.baseUrl ?: BuildConfig.DEFAULT_BASE_URL) }
    var tokenField by remember(settings) { mutableStateOf(settings?.apiToken ?: "") }
    var tokenVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ConnectionStatusCard(connectionState)

            Text("Server connection", style = MaterialTheme.typography.titleMedium)
            Text(
                "Point this app at your own Hyperflow api-server, the same way you would " +
                    "open the operator panel in a browser. The server URL should include the " +
                    "/v1/ path prefix.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = baseUrlField,
                onValueChange = { baseUrlField = it },
                label = { Text("Server URL") },
                placeholder = { Text("http://10.0.2.2:8080/v1/") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("Use 10.0.2.2 instead of localhost when testing against an emulator running on the same machine as docker-compose.") },
            )

            OutlinedTextField(
                value = tokenField,
                onValueChange = { tokenField = it },
                label = { Text("API token") },
                placeholder = { Text("Bearer token (API_TOKEN)") },
                singleLine = true,
                visualTransformation = if (tokenVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { tokenVisible = !tokenVisible }) {
                        Icon(
                            if (tokenVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (tokenVisible) "Hide token" else "Show token",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { viewModel.save(baseUrlField.trim(), tokenField.trim()) },
                modifier = Modifier.fillMaxWidth(),
                enabled = baseUrlField.isNotBlank(),
            ) {
                Text("Save and connect")
            }

            OutlinedButton(
                onClick = { viewModel.disconnect() },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Disconnect")
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            Text("About", style = MaterialTheme.typography.titleMedium)
            Text(
                "Hyperflow Operator is a native client for your self-hosted Hyperflow " +
                    "platform — it talks to the same REST API as the web operator panel. " +
                    "Your token is stored on this device only and is never sent anywhere " +
                    "except the server URL you configure above.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ConnectionStatusCard(state: ConnectionState) {
    val (icon, text, color) = when (state) {
        ConnectionState.CONFIGURED -> Triple(Icons.Filled.CheckCircle, "Configured — requests will include your token", MaterialTheme.colorScheme.primary)
        ConnectionState.NO_TOKEN -> Triple(Icons.Filled.WarningAmber, "Server URL set, but no API token — requests may be rejected", MaterialTheme.colorScheme.tertiary)
        ConnectionState.UNCONFIGURED -> Triple(Icons.Filled.WarningAmber, "Not configured yet", MaterialTheme.colorScheme.error)
    }
    Card {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = color)
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
