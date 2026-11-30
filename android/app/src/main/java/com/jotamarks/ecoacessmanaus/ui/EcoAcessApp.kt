package com.jotamarks.ecoacessmanaus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jotamarks.ecoacessmanaus.ui.accessibility.applyColorBlindFilter
import com.jotamarks.ecoacessmanaus.ui.screens.*
import com.jotamarks.ecoacessmanaus.ui.theme.EcoAcessTheme
import com.jotamarks.ecoacessmanaus.ui.viewmodel.AppScreen
import com.jotamarks.ecoacessmanaus.ui.viewmodel.EcoAcessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoAcessApp(
    viewModel: EcoAcessViewModel,
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    EcoAcessTheme(
        contrastMode = uiState.accessibility.contrastMode,
        fontSize = uiState.accessibility.fontSize
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .applyColorBlindFilter(
                    type = uiState.accessibility.colorBlindnessType,
                    enabled = uiState.accessibility.simulateFilter
                )
        ) {
            val isLoggedIn = uiState.currentUser != null &&
                uiState.currentScreen != AppScreen.LOGIN &&
                uiState.currentScreen != AppScreen.REGISTER

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (isLoggedIn) {
                        val user = uiState.currentUser!!
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Eco,
                                            contentDescription = "EcoAcess Manaus",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "EcoAcess Manaus",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (uiState.isSyncedWithServer) Color(0xFF10B981)
                                                        else Color(0xFFF59E0B)
                                                    )
                                            )
                                            Text(
                                                text = if (uiState.isSyncedWithServer) "Sincronizado Web" else "Modo Local",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            },
                            actions = {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .clickable { viewModel.navigate(AppScreen.REWARDS) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "EcoPontos",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${user.ecoPoints} pts",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                IconButton(onClick = { viewModel.syncFromServer() }) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sincronizar com Web",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(onClick = { viewModel.logout() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "Sair da conta",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (isLoggedIn) {
                        val isAdmin = uiState.currentUser?.role == "admin"
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            NavigationBarItem(
                                selected = uiState.currentScreen == AppScreen.HOME,
                                onClick = { viewModel.navigate(AppScreen.HOME) },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                                label = { Text("Início", maxLines = 1) }
                            )
                            NavigationBarItem(
                                selected = uiState.currentScreen == AppScreen.CAMERA,
                                onClick = { viewModel.navigate(AppScreen.CAMERA) },
                                icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Câmera IA") },
                                label = { Text("Câmera", maxLines = 1) }
                            )
                            NavigationBarItem(
                                selected = uiState.currentScreen == AppScreen.MAP,
                                onClick = { viewModel.navigate(AppScreen.MAP) },
                                icon = { Icon(Icons.Default.Map, contentDescription = "Mapa PEVs") },
                                label = { Text("PEVs", maxLines = 1) }
                            )
                            NavigationBarItem(
                                selected = uiState.currentScreen == AppScreen.HISTORY || uiState.currentScreen == AppScreen.REWARDS,
                                onClick = {
                                    val next = if (uiState.currentScreen == AppScreen.REWARDS) AppScreen.HISTORY else AppScreen.REWARDS
                                    viewModel.navigate(next)
                                },
                                icon = { Icon(Icons.Default.CardGiftcard, contentDescription = "Prêmios") },
                                label = { Text("Prêmios", maxLines = 1) }
                            )
                            NavigationBarItem(
                                selected = uiState.currentScreen == AppScreen.ACCESSIBILITY || uiState.currentScreen == AppScreen.ADMIN,
                                onClick = {
                                    viewModel.navigate(if (isAdmin) AppScreen.ADMIN else AppScreen.ACCESSIBILITY)
                                },
                                icon = {
                                    Icon(
                                        if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.AccessibilityNew,
                                        contentDescription = if (isAdmin) "Gestão" else "Acessível"
                                    )
                                },
                                label = { Text(if (isAdmin) "Gestão" else "Acessível", maxLines = 1) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (uiState.currentScreen) {
                        AppScreen.LOGIN -> LoginScreen(
                            uiState = uiState,
                            onLogin = { username, onErr -> viewModel.login(username, onErr) },
                            onGoToRegister = { viewModel.navigate(AppScreen.REGISTER) },
                            onSelectColorBlindness = { type ->
                                viewModel.updateAccessibility { it.copy(colorBlindnessType = type) }
                            },
                            onToggleFilter = { enabled ->
                                viewModel.updateAccessibility { it.copy(simulateFilter = enabled) }
                            },
                            onSync = { viewModel.syncFromServer() }
                        )

                        AppScreen.REGISTER -> RegisterScreen(
                            uiState = uiState,
                            onRegister = { acct, name, email, user, pass, gName, gEmail, colorType, onErr ->
                                viewModel.register(acct, name, email, user, pass, gName, gEmail, colorType, onErr)
                            },
                            onBackToLogin = { viewModel.navigate(AppScreen.LOGIN) }
                        )

                        AppScreen.HOME -> HomeScreen(
                            uiState = uiState,
                            onNavigate = { viewModel.navigate(it) },
                            onSpeak = { viewModel.speakText(it) },
                            onOpenRoute = { viewModel.openRouteToPev(it) }
                        )

                        AppScreen.CAMERA -> CameraIdentifyScreen(
                            uiState = uiState,
                            hasCameraPermission = hasCameraPermission,
                            onRequestCameraPermission = onRequestCameraPermission,
                            onClassifyImage = { viewModel.classifyImage(it) },
                            onClearResult = { viewModel.clearClassificationResult() },
                            onOpenRouteToPev = { viewModel.openRouteToPev(it) },
                            onSpeak = { viewModel.speakText(it) }
                        )

                        AppScreen.MAP -> MapViewScreen(
                            uiState = uiState,
                            onSelectOrigin = { viewModel.selectOriginNode(it) },
                            onSelectPev = { viewModel.selectPevAndRoute(it) },
                            onSelectAlgorithm = { viewModel.selectRouteAlgorithm(it) },
                            onSpeak = { viewModel.speakText(it) }
                        )

                        AppScreen.HISTORY -> HistoryScreen(
                            uiState = uiState,
                            onOpenRoute = { viewModel.openRouteToPev(it) },
                            onGoToCamera = { viewModel.navigate(AppScreen.CAMERA) },
                            onSpeak = { viewModel.speakText(it) }
                        )

                        AppScreen.REWARDS -> RewardsScreen(
                            uiState = uiState,
                            onRedeem = { viewModel.redeemReward(it) },
                            onDismissClaimed = { viewModel.dismissClaimedReward() },
                            onGoToHistory = { viewModel.navigate(AppScreen.HISTORY) }
                        )

                        AppScreen.ACCESSIBILITY -> AccessibilityScreen(
                            uiState = uiState,
                            onUpdateAccessibility = { viewModel.updateAccessibility(it) },
                            onUpdateServerUrl = { viewModel.updateServerUrl(it) },
                            onSyncNow = { viewModel.syncFromServer() },
                            onSpeakTest = {
                                viewModel.speakText("EcoAcess Manaus. Leitor de voz em português ativo e sincronizado.")
                            }
                        )

                        AppScreen.ADMIN -> AdminPanelScreen(
                            uiState = uiState,
                            onToggleUserBlocked = { viewModel.toggleUserBlocked(it) },
                            onAddPev = { name, neighborhood, address, hours, cats ->
                                viewModel.addPev(name, neighborhood, address, hours, cats)
                            },
                            onDeletePev = { viewModel.deletePev(it) },
                            onGoToAccessibility = { viewModel.navigate(AppScreen.ACCESSIBILITY) }
                        )
                    }
                }
            }
        }
    }
}
