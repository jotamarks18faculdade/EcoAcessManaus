package com.jotamarks.ecoacessmanaus.domain.model

import com.google.gson.annotations.SerializedName

enum class ColorBlindnessType(val apiValue: String, val label: String, val desc: String) {
    NONE("none", "Visão Típica", "Sem daltonismo diagnosticado"),
    PROTANOPIA("protanopia", "Protanopia", "Dificuldade com vermelho"),
    DEUTERANOPIA("deuteranopia", "Deuteranopia", "Dificuldade com verde"),
    TRITANOPIA("tritanopia", "Tritanopia", "Dificuldade com azul/amarelo"),
    ACHROMATOPSIA("achromatopsia", "Acromatopsia", "Visão monocromática (P&B)"),
    UNKNOWN("unknown", "Não Sei Informar", "Símbolos ColorADD + hachuras");

    companion object {
        fun fromApi(value: String?): ColorBlindnessType =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: NONE
    }
}

enum class ContrastMode(val label: String) {
    NORMAL("Padrão Escuro"),
    HIGH_CONTRAST_DARK("Alto Contraste Escuro"),
    HIGH_CONTRAST_LIGHT("Alto Contraste Claro"),
    YELLOW_BLACK("Amarelo sobre Preto")
}

enum class FontSizeOption(val label: String, val scaleMultiplier: Float) {
    NORMAL("Normal", 1.0f),
    LARGE("Grande", 1.15f),
    EXTRA_LARGE("Extra Grande", 1.30f)
}

enum class WasteCategory(val apiValue: String) {
    PLASTIC("plastic"),
    PAPER("paper"),
    GLASS("glass"),
    METAL("metal"),
    ORGANIC("organic"),
    ELECTRONIC("electronic"),
    HAZARDOUS("hazardous");

    companion object {
        fun fromApi(value: String?): WasteCategory =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: PLASTIC
    }
}

enum class AccountProfileType(val apiValue: String) {
    INDIVIDUAL("individual"),
    FAMILY("family")
}

data class AccessibilitySettings(
    val colorBlindnessType: ColorBlindnessType = ColorBlindnessType.DEUTERANOPIA,
    val simulateFilter: Boolean = true,
    val contrastMode: ContrastMode = ContrastMode.NORMAL,
    val fontSize: FontSizeOption = FontSizeOption.NORMAL,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val speechEnabled: Boolean = true,
    val showColorAddSymbols: Boolean = true,
    val showTexturePatterns: Boolean = true,
    val showDescriptiveText: Boolean = true
)

data class WasteCategoryInfo(
    val id: String,
    val name: String,
    val colorName: String,
    val baseColor: String,
    val colorAddSymbol: String,
    val patternId: String,
    val patternDescription: String,
    val iconName: String,
    val standardDisposalNotice: String,
    val decompositionTime: String
)

data class WasteIdentificationResult(
    val id: String,
    val name: String,
    val category: String,
    val confidence: Double,
    val imageUrl: String,
    val timestamp: String,
    val instructions: List<String>,
    val cleanlinessNotice: String,
    val decompositionTime: String,
    val environmentalImpact: String,
    val ecoPoints: Int,
    val recommendedPevId: String,
    val userId: String? = null,
    val notice: String? = null
)

data class Coordinates(
    val lat: Double,
    val lng: Double,
    val x: Float,
    val y: Float
)

data class PevLocation(
    val id: String,
    val name: String,
    val neighborhood: String,
    val address: String,
    val reference: String,
    val coordinates: Coordinates,
    val acceptedCategories: List<String>,
    val openingHours: String,
    val managedBy: String,
    val contactPhone: String? = null
)

data class MotivationalQuote(
    val id: String,
    val text: String,
    val authorOrContext: String,
    val theme: String,
    val active: Boolean
)

data class DailyWallpaper(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val themeTag: String,
    val photographerOrSource: String,
    val active: Boolean
)

data class DayThemeData(
    val wallpaper: DailyWallpaper,
    val quote: MotivationalQuote,
    val dateFormatted: String,
    val dayOfWeekName: String,
    val themeTag: String
)

data class UserProfile(
    val id: String,
    val name: String,
    val username: String,
    val email: String,
    val colorBlindnessType: String,
    val ecoPoints: Int,
    val level: String,
    val role: String,
    val createdAt: String,
    val isBlocked: Boolean? = false,
    val accountType: String? = "individual",
    val guardianName: String? = null,
    val guardianEmail: String? = null
)

data class PartnerReward(
    val id: String,
    val partnerName: String,
    val title: String,
    val description: String,
    val pointsCost: Int,
    val category: String,
    val discountCode: String,
    val icon: String
)

data class GraphNode(
    val id: String,
    val name: String,
    val x: Float,
    val y: Float,
    val neighborhood: String
)

data class GraphEdge(
    val from: String,
    val to: String,
    val distanceKm: Double,
    val streetName: String
)

data class RouteInstruction(
    val step: Int,
    val instruction: String,
    val street: String,
    val distanceKm: Double,
    val icon: String
)

data class RoutePath(
    val nodes: List<GraphNode>,
    val totalDistanceKm: Double,
    val estimatedMinutes: Int,
    val instructions: List<RouteInstruction>
)

// API Request / Response DTOs
data class BootstrapResponse(
    val users: List<UserProfile>?,
    val pevs: List<PevLocation>?,
    val history: List<WasteIdentificationResult>?,
    val rewards: List<PartnerReward>?,
    val wallpapers: List<DailyWallpaper>?,
    val quotes: List<MotivationalQuote>?,
    val updatedAt: String?
)

data class LoginRequest(val username: String)

data class RegisterRequest(
    val name: String,
    val email: String,
    val username: String,
    val colorBlindnessType: String,
    val accountType: String,
    val guardianName: String? = null,
    val guardianEmail: String? = null
)

data class AuthResponse(
    val user: UserProfile?,
    val error: String? = null,
    val blocked: Boolean? = null
)

data class ClassifyWasteRequest(val image: String)

data class RecordHistoryRequest(
    val item: WasteIdentificationResult,
    val userId: String?
)

data class RecordHistoryResponse(
    val item: WasteIdentificationResult?,
    val user: UserProfile?
)

data class RedeemRewardRequest(
    val userId: String,
    val rewardId: String
)

data class RedeemRewardResponse(
    val success: Boolean,
    val user: UserProfile?,
    val reward: PartnerReward?,
    val error: String?
)

data class RouteResponse(
    val route: RoutePath?,
    val algorithm: String?
)

data class CreatePevRequest(
    val name: String,
    val neighborhood: String,
    val address: String,
    val reference: String = "Ponto Adicionado pelo Aplicativo Android",
    val coordinates: Coordinates = Coordinates(-3.1190, -60.0217, 500f, 500f),
    val acceptedCategories: List<String>,
    val openingHours: String,
    val managedBy: String = "SEMULSP Manaus"
)

data class PevResponse(val pev: PevLocation?)
data class UserResponse(val user: UserProfile?)
