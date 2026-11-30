package com.jotamarks.ecoacessmanaus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jotamarks.ecoacessmanaus.domain.model.*
import com.jotamarks.ecoacessmanaus.ui.viewmodel.EcoAcessUiState

@Composable
fun AccessibilityScreen(
    uiState: EcoAcessUiState,
    onUpdateAccessibility: ((AccessibilitySettings) -> AccessibilitySettings) -> Unit,
    onUpdateServerUrl: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSpeakTest: () -> Unit
) {
    val acc = uiState.accessibility
    var serverUrlDraft by remember(uiState.serverBaseUrl) { mutableStateOf(uiState.serverBaseUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Acessibilidade Inclusiva & Sincronização",
            style = MaterialTheme.typography.titleLarge
        )

        // Daltonism Filter Matrix Section
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Filtro Cromático Hardware (ColorMatrix)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Aplica matrizes Machado/Brettel em tempo real.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = acc.simulateFilter,
                        onCheckedChange = { checked ->
                            onUpdateAccessibility { it.copy(simulateFilter = checked) }
                        }
                    )
                }

                ColorBlindnessType.entries.forEach { type ->
                    val selected = acc.colorBlindnessType == type
                    OutlinedCard(
                        onClick = { onUpdateAccessibility { it.copy(colorBlindnessType = type) } },
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(type.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(type.desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            RadioButton(
                                selected = selected,
                                onClick = { onUpdateAccessibility { it.copy(colorBlindnessType = type) } }
                            )
                        }
                    }
                }
            }
        }

        // Contrast & Typography Section
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Contraste & Tipografia", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                ContrastMode.entries.forEach { mode ->
                    FilterChip(
                        selected = acc.contrastMode == mode,
                        onClick = { onUpdateAccessibility { it.copy(contrastMode = mode) } },
                        label = { Text(mode.label, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Tamanho do Texto", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontSizeOption.entries.forEach { size ->
                        FilterChip(
                            selected = acc.fontSize == size,
                            onClick = { onUpdateAccessibility { it.copy(fontSize = size) } },
                            label = { Text(size.label, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Multimodal Switches
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Recursos Sensoriais e ColorADD", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                AccessibilitySwitchRow("Leitor de Voz PT-BR (TextToSpeech)", acc.speechEnabled) { v ->
                    onUpdateAccessibility { it.copy(speechEnabled = v) }
                }
                AccessibilitySwitchRow("Feedback Sonoro", acc.soundEnabled) { v ->
                    onUpdateAccessibility { it.copy(soundEnabled = v) }
                }
                AccessibilitySwitchRow("Vibração Háptica", acc.vibrationEnabled) { v ->
                    onUpdateAccessibility { it.copy(vibrationEnabled = v) }
                }
                AccessibilitySwitchRow("Símbolos ColorADD nos Materiais", acc.showColorAddSymbols) { v ->
                    onUpdateAccessibility { it.copy(showColorAddSymbols = v) }
                }
                AccessibilitySwitchRow("Padrões Táteis / Hachuras", acc.showTexturePatterns) { v ->
                    onUpdateAccessibility { it.copy(showTexturePatterns = v) }
                }

                OutlinedButton(
                    onClick = onSpeakTest,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Testar Voz Acessível PT-BR")
                }
            }
        }

        // Shared Backend API Endpoint Configuration
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Servidor Compartilhado (Web + Android)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = "Status: ${if (uiState.isSyncedWithServer) "Conectado" else "Modo local offline"}. Emulador Android usa http://10.0.2.2:3000/ por padrão.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = serverUrlDraft,
                    onValueChange = { serverUrlDraft = it },
                    label = { Text("URL da API Compartilhada") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onUpdateServerUrl(serverUrlDraft) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Salvar URL", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onSyncNow,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sincronizar", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AccessibilitySwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AdminPanelScreen(
    uiState: EcoAcessUiState,
    onToggleUserBlocked: (String) -> Unit,
    onAddPev: (String, String, String, String, List<String>) -> Unit,
    onDeletePev: (String) -> Unit,
    onGoToAccessibility: () -> Unit
) {
    var pevName by remember { mutableStateOf("") }
    var pevNeighborhood by remember { mutableStateOf("") }
    var pevAddress by remember { mutableStateOf("") }
    var pevHours by remember { mutableStateOf("Seg a Sex 08:00 às 17:00") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Painel de Gestão SEMULSP", style = MaterialTheme.typography.titleLarge)
                Text("Dados compartilhados em tempo real com a Web.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onGoToAccessibility) {
                Icon(Icons.Default.AccessibilityNew, contentDescription = "Acessibilidade")
            }
        }

        // KPIs Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminMetricCard("Usuários", "${uiState.userList.size}", Modifier.weight(1f))
            AdminMetricCard("PEVs Ativos", "${uiState.pevs.size}", Modifier.weight(1f))
            AdminMetricCard("Descartes", "${uiState.history.size}", Modifier.weight(1f))
        }

        // Add PEV Form
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Cadastrar Novo PEV em Manaus", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                OutlinedTextField(
                    value = pevName,
                    onValueChange = { pevName = it },
                    label = { Text("Nome do PEV") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pevNeighborhood,
                    onValueChange = { pevNeighborhood = it },
                    label = { Text("Bairro") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pevAddress,
                    onValueChange = { pevAddress = it },
                    label = { Text("Endereço") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pevHours,
                    onValueChange = { pevHours = it },
                    label = { Text("Horário de Funcionamento") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onAddPev(pevName, pevNeighborhood, pevAddress, pevHours, listOf("plastic", "paper", "glass", "metal"))
                        pevName = ""
                        pevNeighborhood = ""
                        pevAddress = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Adicionar PEV Sincronizado", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Users List
        Text("Usuários Cadastrados (${uiState.userList.size})", style = MaterialTheme.typography.titleMedium)
        uiState.userList.forEach { u ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("@${u.username} • ${u.ecoPoints} pts • ${u.accountType ?: "individual"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (u.role != "admin") {
                        val blocked = u.isBlocked == true
                        OutlinedButton(
                            onClick = { onToggleUserBlocked(u.id) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (blocked) MaterialTheme.colorScheme.primary else Color(0xFFF87171)
                            )
                        ) {
                            Text(if (blocked) "Desbloquear" else "Bloquear", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // PEVs List
        Text("Pontos de Entrega Voluntária (${uiState.pevs.size})", style = MaterialTheme.typography.titleMedium)
        uiState.pevs.forEach { pev ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pev.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${pev.neighborhood} • ${pev.openingHours}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeletePev(pev.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remover PEV", tint = Color(0xFFF87171))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AdminMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Black, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
