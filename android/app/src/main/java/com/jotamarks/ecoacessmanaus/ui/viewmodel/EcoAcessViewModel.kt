package com.jotamarks.ecoacessmanaus.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jotamarks.ecoacessmanaus.data.local.AccessibilityPreferences
import com.jotamarks.ecoacessmanaus.data.repository.EcoAcessRepository
import com.jotamarks.ecoacessmanaus.domain.graph.ManausGraphRouter
import com.jotamarks.ecoacessmanaus.domain.model.*
import com.jotamarks.ecoacessmanaus.domain.rules.BusinessRules
import com.jotamarks.ecoacessmanaus.domain.rules.DefaultSeedData
import com.jotamarks.ecoacessmanaus.ui.accessibility.AccessibilityFeedbackManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppScreen(val route: String, val title: String) {
    LOGIN("login", "Entrar"),
    REGISTER("register", "Cadastro"),
    HOME("home", "Início"),
    CAMERA("camera", "Câmera IA"),
    MAP("map", "PEVs"),
    HISTORY("history", "Histórico"),
    REWARDS("rewards", "Prêmios"),
    ACCESSIBILITY("accessibility", "Acessível"),
    ADMIN("admin", "Gestão")
}

data class EcoAcessUiState(
    val currentScreen: AppScreen = AppScreen.LOGIN,
    val currentUser: UserProfile? = null,
    val accessibility: AccessibilitySettings = AccessibilitySettings(),
    val userList: List<UserProfile> = DefaultSeedData.users,
    val pevs: List<PevLocation> = DefaultSeedData.pevs,
    val history: List<WasteIdentificationResult> = emptyList(),
    val rewards: List<PartnerReward> = DefaultSeedData.rewards,
    val wallpapers: List<DailyWallpaper> = DefaultSeedData.wallpapers,
    val quotes: List<MotivationalQuote> = DefaultSeedData.quotes,
    val dayTheme: DayThemeData = BusinessRules.getDailyTheme(DefaultSeedData.wallpapers, DefaultSeedData.quotes),
    val selectedPevId: String = DefaultSeedData.pevs.first().id,
    val originNodeId: String = "adrianopolis",
    val routeAlgorithm: String = "astar",
    val activeRoute: RoutePath? = ManausGraphRouter.calculateShortestPath("adrianopolis", "cidadenova", "astar"),
    val isLoadingAuth: Boolean = false,
    val isClassifying: Boolean = false,
    val lastClassificationResult: WasteIdentificationResult? = null,
    val lastClaimedReward: PartnerReward? = null,
    val statusMessage: String? = null,
    val isSyncedWithServer: Boolean = false,
    val serverBaseUrl: String = ""
)

class EcoAcessViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AccessibilityPreferences(application)
    private val repository = EcoAcessRepository(prefs)
    val feedback = AccessibilityFeedbackManager(application)

    private val _uiState = MutableStateFlow(
        EcoAcessUiState(
            accessibility = prefs.loadAccessibility(),
            serverBaseUrl = prefs.getServerBaseUrl()
        )
    )
    val uiState: StateFlow<EcoAcessUiState> = _uiState.asStateFlow()

    init {
        syncFromServer()
        // Periodic sync every 15s to reflect updates created on the Web platform simultaneously
        viewModelScope.launch {
            while (isActive) {
                delay(15_000)
                syncFromServer()
            }
        }
    }

    fun syncFromServer() {
        viewModelScope.launch {
            val result = repository.fetchBootstrap()
            result.onSuccess { boot ->
                _uiState.update { state ->
                    val updatedUsers = boot.users?.ifEmpty { state.userList } ?: state.userList
                    val updatedWallpapers = boot.wallpapers?.ifEmpty { state.wallpapers } ?: state.wallpapers
                    val updatedQuotes = boot.quotes?.ifEmpty { state.quotes } ?: state.quotes
                    val refreshedCurrentUser = state.currentUser?.let { active ->
                        updatedUsers.firstOrNull { it.id == active.id || it.username == active.username } ?: active
                    }
                    state.copy(
                        userList = updatedUsers,
                        currentUser = refreshedCurrentUser,
                        pevs = boot.pevs?.ifEmpty { state.pevs } ?: state.pevs,
                        history = boot.history ?: state.history,
                        rewards = boot.rewards?.ifEmpty { state.rewards } ?: state.rewards,
                        wallpapers = updatedWallpapers,
                        quotes = updatedQuotes,
                        dayTheme = BusinessRules.getDailyTheme(updatedWallpapers, updatedQuotes),
                        isSyncedWithServer = true
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isSyncedWithServer = false) }
            }
        }
    }

    fun navigate(screen: AppScreen) {
        val acc = _uiState.value.accessibility
        feedback.playClick(acc.soundEnabled, acc.vibrationEnabled)
        _uiState.update { it.copy(currentScreen = screen, statusMessage = null) }
    }

    fun updateAccessibility(transform: (AccessibilitySettings) -> AccessibilitySettings) {
        val updated = transform(_uiState.value.accessibility)
        prefs.saveAccessibility(updated)
        feedback.playClick(updated.soundEnabled, updated.vibrationEnabled)
        _uiState.update { it.copy(accessibility = updated) }
    }

    fun updateServerUrl(newUrl: String) {
        prefs.saveServerBaseUrl(newUrl)
        _uiState.update { it.copy(serverBaseUrl = newUrl) }
        syncFromServer()
    }

    fun login(username: String, onError: (String) -> Unit = {}) {
        if (username.isBlank()) {
            onError("Informe seu usuário ou e-mail.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAuth = true) }
            val result = repository.login(username, _uiState.value.userList)
            result.onSuccess { user ->
                prefs.saveLastUsername(user.username)
                val acc = _uiState.value.accessibility
                val syncedColor = ColorBlindnessType.fromApi(user.colorBlindnessType)
                val nextAcc = if (syncedColor != ColorBlindnessType.NONE) {
                    acc.copy(colorBlindnessType = syncedColor).also { prefs.saveAccessibility(it) }
                } else acc
                feedback.playSuccess(nextAcc.soundEnabled, nextAcc.vibrationEnabled)
                _uiState.update {
                    it.copy(
                        isLoadingAuth = false,
                        currentUser = user,
                        accessibility = nextAcc,
                        currentScreen = if (user.role == "admin") AppScreen.ADMIN else AppScreen.HOME,
                        statusMessage = "Bem-vindo(a), ${user.name}!"
                    )
                }
                syncFromServer()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingAuth = false) }
                onError(err.message ?: "Credenciais inválidas ou usuário bloqueado.")
            }
        }
    }

    fun register(
        accountType: AccountProfileType,
        name: String,
        email: String,
        username: String,
        password: String,
        guardianName: String,
        guardianEmail: String,
        colorType: ColorBlindnessType,
        onError: (String) -> Unit
    ) {
        val validationError = BusinessRules.validateRegistration(
            accountType, name, email, username, password, guardianName, guardianEmail
        )
        if (validationError != null) {
            onError(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAuth = true) }
            val req = RegisterRequest(
                name = name.trim(),
                email = email.trim(),
                username = username.trim().lowercase().replace(" ", "."),
                colorBlindnessType = colorType.apiValue,
                accountType = accountType.apiValue,
                guardianName = if (accountType == AccountProfileType.FAMILY) guardianName.trim() else null,
                guardianEmail = if (accountType == AccountProfileType.FAMILY) guardianEmail.trim() else null
            )
            val result = repository.register(req)
            result.onSuccess { createdUser ->
                val updatedAcc = _uiState.value.accessibility.copy(colorBlindnessType = colorType)
                prefs.saveAccessibility(updatedAcc)
                prefs.saveLastUsername(createdUser.username)
                feedback.playSuccess(updatedAcc.soundEnabled, updatedAcc.vibrationEnabled)
                _uiState.update {
                    it.copy(
                        isLoadingAuth = false,
                        currentUser = createdUser,
                        userList = (it.userList + createdUser).distinctBy { u -> u.id },
                        accessibility = updatedAcc,
                        currentScreen = AppScreen.HOME,
                        statusMessage = "Conta criada com +150 EcoPontos de boas-vindas!"
                    )
                }
                syncFromServer()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingAuth = false) }
                onError(err.message ?: "Não foi possível concluir o cadastro.")
            }
        }
    }

    fun logout() {
        val acc = _uiState.value.accessibility
        feedback.playClick(acc.soundEnabled, acc.vibrationEnabled)
        _uiState.update { it.copy(currentUser = null, currentScreen = AppScreen.LOGIN) }
    }

    fun classifyImage(base64DataUri: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isClassifying = true, lastClassificationResult = null) }
            val result = repository.classifyWasteImage(base64DataUri)
            val currentUser = _uiState.value.currentUser
            val updatedLocalUser = currentUser?.let { u ->
                val newPoints = u.ecoPoints + result.ecoPoints
                u.copy(
                    ecoPoints = newPoints,
                    level = BusinessRules.computeLevelForPoints(newPoints, u.level, u.accountType)
                )
            }
            val acc = _uiState.value.accessibility
            feedback.playSuccess(acc.soundEnabled, acc.vibrationEnabled)
            if (acc.speechEnabled) {
                val catInfo = BusinessRules.getCategoryInfo(result.category)
                feedback.speak(
                    "Identificado: ${result.name}. Categoria ${catInfo.name}. ${catInfo.colorAddSymbol}. Você ganhou ${result.ecoPoints} EcoPontos.",
                    enabled = true
                )
            }

            _uiState.update { state ->
                state.copy(
                    isClassifying = false,
                    lastClassificationResult = result,
                    history = listOf(result) + state.history,
                    currentUser = updatedLocalUser ?: state.currentUser,
                    selectedPevId = result.recommendedPevId
                )
            }

            // Persist to shared server for simultaneous Web visibility
            val remoteUser = repository.syncHistoryItem(result, currentUser?.id)
            if (remoteUser != null) {
                _uiState.update { it.copy(currentUser = remoteUser) }
            }
        }
    }

    fun clearClassificationResult() {
        _uiState.update { it.copy(lastClassificationResult = null) }
    }

    fun openRouteToPev(pevId: String) {
        _uiState.update { it.copy(selectedPevId = pevId, currentScreen = AppScreen.MAP) }
        recomputeRoute(pevId, _uiState.value.originNodeId, _uiState.value.routeAlgorithm)
    }

    fun selectPevAndRoute(pevId: String) {
        _uiState.update { it.copy(selectedPevId = pevId) }
        recomputeRoute(pevId, _uiState.value.originNodeId, _uiState.value.routeAlgorithm)
    }

    fun selectOriginNode(nodeId: String) {
        _uiState.update { it.copy(originNodeId = nodeId) }
        recomputeRoute(_uiState.value.selectedPevId, nodeId, _uiState.value.routeAlgorithm)
    }

    fun selectRouteAlgorithm(algorithm: String) {
        _uiState.update { it.copy(routeAlgorithm = algorithm) }
        recomputeRoute(_uiState.value.selectedPevId, _uiState.value.originNodeId, algorithm)
    }

    private fun recomputeRoute(pevId: String, originNodeId: String, algorithm: String) {
        val targetNodeId = BusinessRules.getPevGraphNodeId(pevId)
        viewModelScope.launch {
            val route = repository.computeRoute(originNodeId, targetNodeId, algorithm)
            _uiState.update { it.copy(activeRoute = route) }
        }
    }

    fun redeemReward(reward: PartnerReward) {
        val user = _uiState.value.currentUser ?: return
        if (user.ecoPoints < reward.pointsCost) {
            _uiState.update { it.copy(statusMessage = "EcoPontos insuficientes para este benefício.") }
            return
        }
        viewModelScope.launch {
            val acc = _uiState.value.accessibility
            feedback.playSuccess(acc.soundEnabled, acc.vibrationEnabled)
            val updated = user.copy(ecoPoints = user.ecoPoints - reward.pointsCost)
            _uiState.update {
                it.copy(
                    currentUser = updated,
                    lastClaimedReward = reward,
                    statusMessage = "Cupom ${reward.discountCode} resgatado!"
                )
            }
            val remote = repository.redeemReward(user.id, reward.id)
            remote.getOrNull()?.let { remoteUser ->
                _uiState.update { it.copy(currentUser = remoteUser) }
            }
        }
    }

    fun dismissClaimedReward() {
        _uiState.update { it.copy(lastClaimedReward = null) }
    }

    fun toggleUserBlocked(userId: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    userList = state.userList.map { u ->
                        if (u.id == userId) u.copy(isBlocked = !(u.isBlocked ?: false)) else u
                    }
                )
            }
            repository.toggleUserBlocked(userId)
        }
    }

    fun addPev(name: String, neighborhood: String, address: String, hours: String, categories: List<String>) {
        if (name.isBlank() || neighborhood.isBlank()) return
        viewModelScope.launch {
            val created = repository.createPev(
                CreatePevRequest(
                    name = name.trim(),
                    neighborhood = neighborhood.trim(),
                    address = address.ifBlank { "Manaus, AM" },
                    acceptedCategories = categories.ifEmpty { listOf("plastic", "paper") },
                    openingHours = hours.ifBlank { "Seg a Sex 08:00 às 17:00" }
                )
            )
            if (created != null) {
                _uiState.update { it.copy(pevs = it.pevs + created, statusMessage = "PEV adicionado e sincronizado!") }
            }
        }
    }

    fun deletePev(pevId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(pevs = it.pevs.filterNot { p -> p.id == pevId }) }
            repository.deletePev(pevId)
        }
    }

    fun speakText(text: String) {
        feedback.speak(text, _uiState.value.accessibility.speechEnabled)
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        feedback.shutdown()
    }
}
