package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.AiCoachEngine
import com.example.ui.AppUiState
import com.example.ui.components.TacticalCard
import com.example.ui.components.TagPill
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.PillShape
import com.example.ui.theme.StormPurple
import com.example.ui.theme.TextSecondary

@Composable
fun AiCoachScreen(
    state: AppUiState,
    onAskCoach: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit
) {
    var inputDraft by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var keyDraft by remember(state.userGeminiApiKey) { mutableStateOf(state.userGeminiApiKey) }

    val activeEngineLabel = when {
        state.userGeminiApiKey.isNotBlank() && state.isOnline -> "Modo Híbrido · Gemini Online + Respaldo Local"
        state.userGeminiApiKey.isNotBlank() && !state.isOnline -> "Sin red · Motor Táctico Local activo"
        else -> "Motor Táctico Local (100 % Offline e Instantáneo)"
    }

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = ElevatedCard,
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = CyanElectric, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Coach IA Táctico", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(activeEngineLabel, style = MaterialTheme.typography.labelSmall, color = EmeraldWin)
                        }
                    }
                    IconButton(
                        onClick = { showSettings = !showSettings },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("coach_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Ajustes de API opcional", tint = CyanElectric)
                    }
                }

                AnimatedVisibility(visible = showSettings, enter = hudAnimEnter, exit = hudAnimExit) {
                    TacticalCard(borderColor = CyanElectric.copy(alpha = 0.55f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Key, null, tint = CyanElectric, modifier = Modifier.size(18.dp))
                            Text("Conexión Opcional a Gemini API", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Aviso de seguridad: esta clave opcional es tuya y se guarda solo localmente en tu dispositivo (nunca en el código). Si está vacía o falla la red, el Coach usa automáticamente el Motor Táctico Local offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = keyDraft,
                            onValueChange = { keyDraft = it },
                            label = { Text("Tu clave API de Gemini (opcional)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSaveApiKey(keyDraft) },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Guardar clave")
                            }
                            OutlinedButton(
                                onClick = {
                                    keyDraft = ""
                                    onClearApiKey()
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = DangerCoral, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Borrar", color = DangerCoral)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiCoachEngine.quickPrompts.forEach { prompt ->
                        Surface(
                            onClick = { onAskCoach(prompt) },
                            shape = PillShape,
                            color = CyanContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f)),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanElectric,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.coachMessages, key = { it.id }) { msg ->
                val container = if (msg.isUser) CyanContainer.copy(alpha = 0.45f) else ElevatedCard
                val border = if (msg.isUser) CyanElectric.copy(alpha = 0.6f) else BorderSlate

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = container,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TagPill(
                            text = msg.engineBadge,
                            accentColor = if (msg.isUser) CyanElectric else if ("Gemini" in msg.engineBadge) StormPurple else EmeraldWin
                        )
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (state.isCoachThinking) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Analizando tus estadísticas...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Surface(
            color = ElevatedCard,
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputDraft,
                    onValueChange = { inputDraft = it },
                    placeholder = { Text("Pregunta a tu Coach táctico...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("coach_input")
                )
                Button(
                    onClick = {
                        if (inputDraft.isNotBlank()) {
                            onAskCoach(inputDraft)
                            inputDraft = ""
                        }
                    },
                    enabled = inputDraft.isNotBlank() && !state.isCoachThinking,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("coach_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Enviar")
                }
            }
        }
    }
}
