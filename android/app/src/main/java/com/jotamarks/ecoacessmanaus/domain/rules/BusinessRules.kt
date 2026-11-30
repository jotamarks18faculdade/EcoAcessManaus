package com.jotamarks.ecoacessmanaus.domain.rules

import com.jotamarks.ecoacessmanaus.domain.model.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Regras de negócio compartilhadas entre Web (TypeScript), Backend (Node/Express) e Android (Kotlin).
 */
object BusinessRules {

    val WASTE_CATEGORIES: Map<WasteCategory, WasteCategoryInfo> = mapOf(
        WasteCategory.PLASTIC to WasteCategoryInfo(
            id = "plastic",
            name = "Plástico",
            colorName = "Vermelho (Norma CONAMA)",
            baseColor = "#DC2626",
            colorAddSymbol = "ColorADD: Traço Diagonal (/)",
            patternId = "pattern-plastic",
            patternDescription = "Listras Diagonais a 45 Graus",
            iconName = "Package",
            standardDisposalNotice = "Lave o recipiente para retirar resíduos orgânicos, amasse para reduzir o volume e descarte com a tampa acoplada.",
            decompositionTime = "400 a 450 anos"
        ),
        WasteCategory.PAPER to WasteCategoryInfo(
            id = "paper",
            name = "Papel e Papelão",
            colorName = "Azul (Norma CONAMA)",
            baseColor = "#2563EB",
            colorAddSymbol = "ColorADD: Triângulo para Baixo (▼)",
            patternId = "pattern-paper",
            patternDescription = "Listras Horizontais Paralelas",
            iconName = "FileText",
            standardDisposalNotice = "Mantenha seco e limpo. Dobre as caixas de papelão. Não misture com papel engordurado.",
            decompositionTime = "3 a 6 meses"
        ),
        WasteCategory.GLASS to WasteCategoryInfo(
            id = "glass",
            name = "Vidro",
            colorName = "Verde (Norma CONAMA)",
            baseColor = "#059669",
            colorAddSymbol = "ColorADD: Ampulheta (▲▼)",
            patternId = "pattern-glass",
            patternDescription = "Grade de Losangos Diamantados",
            iconName = "Wine",
            standardDisposalNotice = "Lave garrafas e potes. Se estiver quebrado, envolva em jornal ou caixa para segurança dos catadores.",
            decompositionTime = "Mais de 4.000 anos"
        ),
        WasteCategory.METAL to WasteCategoryInfo(
            id = "metal",
            name = "Metal e Alumínio",
            colorName = "Amarelo (Norma CONAMA)",
            baseColor = "#D97706",
            colorAddSymbol = "ColorADD: Triângulo para Cima (▲)",
            patternId = "pattern-metal",
            patternDescription = "Pontilhado Denso de Círculos",
            iconName = "Zap",
            standardDisposalNotice = "Enxágue latas de conserva ou bebidas e amasse para facilitar o transporte.",
            decompositionTime = "100 a 500 anos"
        ),
        WasteCategory.ORGANIC to WasteCategoryInfo(
            id = "organic",
            name = "Resíduo Orgânico",
            colorName = "Marrom (Norma CONAMA)",
            baseColor = "#92400E",
            colorAddSymbol = "ColorADD: Composto Marrom (/ ▲ ▼)",
            patternId = "pattern-organic",
            patternDescription = "Linhas Onduladas Sinusoidais",
            iconName = "Apple",
            standardDisposalNotice = "Cascas de frutas e sobras vegetais devem ser destinadas à compostagem doméstica ou comunitária.",
            decompositionTime = "2 a 12 meses"
        ),
        WasteCategory.ELECTRONIC to WasteCategoryInfo(
            id = "electronic",
            name = "Eletroeletrônico (E-Waste)",
            colorName = "Verde Petróleo / Tecnológico",
            baseColor = "#0D9488",
            colorAddSymbol = "Circuito Integrado com Pinos",
            patternId = "pattern-electronic",
            patternDescription = "Malha de Microchip e Trilhas",
            iconName = "Cpu",
            standardDisposalNotice = "Nunca jogue no lixo comum. Entregue no ponto de logística reversa de E-Waste em Manaus.",
            decompositionTime = "Indeterminado (tóxico)"
        ),
        WasteCategory.HAZARDOUS to WasteCategoryInfo(
            id = "hazardous",
            name = "Pilhas, Baterias e Perigoso",
            colorName = "Roxo / Alerta",
            baseColor = "#7C3AED",
            colorAddSymbol = "Alerta Triângular (⚠)",
            patternId = "pattern-hazardous",
            patternDescription = "Hachura Cruzada Diagonal Dupla",
            iconName = "AlertTriangle",
            standardDisposalNotice = "Isole os polos com fita adesiva e entregue exclusivamente nos pontos de logística reversa.",
            decompositionTime = "Indeterminado (altamente contaminante)"
        )
    )

    fun getCategoryInfo(categoryApi: String): WasteCategoryInfo =
        WASTE_CATEGORIES[WasteCategory.fromApi(categoryApi)] ?: WASTE_CATEGORIES.getValue(WasteCategory.PLASTIC)

    fun computeLevelForPoints(points: Int, currentLevel: String?, accountType: String?): String {
        if (currentLevel == "Administrador do Sistema") return currentLevel
        return when {
            points >= 1000 -> "Embaixador da Amazônia"
            points >= 500 -> "Guardião dos Igarapés"
            points >= 250 -> "Protetor da Floresta"
            accountType == "family" -> "Guardião Júnior"
            else -> "Cidadão Consciente"
        }
    }

    fun validateRegistration(
        accountType: AccountProfileType,
        name: String,
        email: String,
        username: String,
        password: String,
        guardianName: String,
        guardianEmail: String
    ): String? {
        if (accountType == AccountProfileType.FAMILY) {
            if (guardianName.isBlank() || guardianEmail.isBlank()) {
                return "Preencha o nome e e-mail do responsável."
            }
        }
        if (name.isBlank()) {
            return if (accountType == AccountProfileType.INDIVIDUAL) {
                "Por favor, informe seu nome completo."
            } else {
                "Por favor, informe o nome da criança."
            }
        }
        if (email.isBlank() || !email.contains("@")) {
            return "Por favor, informe um e-mail válido."
        }
        if (username.isBlank()) {
            return "Por favor, informe um nome de usuário para login."
        }
        if (password.isNotBlank() && password.length < 4) {
            return "A senha deve ter ao menos 4 caracteres."
        }
        return null
    }

    fun getDailyTheme(
        wallpapers: List<DailyWallpaper>,
        quotes: List<MotivationalQuote>,
        date: Date = Date()
    ): DayThemeData {
        val activeWps = wallpapers.filter { it.active }.ifEmpty { DefaultSeedData.wallpapers }
        val activeQuotes = quotes.filter { it.active }.ifEmpty { DefaultSeedData.quotes }

        val cal = Calendar.getInstance().apply { time = date }
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH)

        val wpIdx = abs(dayOfMonth - 1) % activeWps.size
        val quoteIdx = abs(dayOfMonth - 1 + month * 2) % activeQuotes.size

        val ptBr = Locale("pt", "BR")
        val dayOfWeek = SimpleDateFormat("EEEE", ptBr).format(date)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() }
        val dateFormatted = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", ptBr).format(date)

        val wp = activeWps[wpIdx]
        val quote = activeQuotes[quoteIdx]

        return DayThemeData(
            wallpaper = wp,
            quote = quote,
            dateFormatted = dateFormatted,
            dayOfWeekName = dayOfWeek,
            themeTag = wp.themeTag
        )
    }

    fun getPevGraphNodeId(pevId: String): String = when (pevId) {
        "pev-sumauma" -> "cidadenova"
        "pev-bilhares" -> "bilhares"
        "ecoponto-redencao" -> "redencao"
        "ecoponto-coroado" -> "coroado"
        "pev-pontanegra" -> "pontanegra"
        "pev-adrianopolis" -> "adrianopolis"
        "central-taruma" -> "taruma"
        "pev-centro-mercado" -> "centro"
        else -> "bilhares"
    }
}

object DefaultSeedData {
    val users = listOf(
        UserProfile(
            id = "admin-1",
            name = "Administrador EcoAcess",
            username = "admin",
            email = "admin@semulsp.manaus.gov.br",
            colorBlindnessType = "none",
            ecoPoints = 1250,
            level = "Administrador do Sistema",
            role = "admin",
            createdAt = "2026-01-10",
            accountType = "individual"
        ),
        UserProfile(
            id = "user-1",
            name = "Thiago Barreto",
            username = "thiago.am",
            email = "thiago.manaus@gmail.com",
            colorBlindnessType = "deuteranopia",
            ecoPoints = 420,
            level = "Guardião dos Igarapés",
            role = "user",
            createdAt = "2026-03-01",
            accountType = "family",
            guardianName = "Carlos Barreto",
            guardianEmail = "carlos.barreto@gmail.com"
        ),
        UserProfile(
            id = "user-2",
            name = "Larissa Marinho (Educadora)",
            username = "larissa.eco",
            email = "larissa.recicla@outlook.com",
            colorBlindnessType = "protanopia",
            ecoPoints = 280,
            level = "Protetor da Floresta",
            role = "user",
            createdAt = "2026-03-15",
            accountType = "individual"
        )
    )

    val pevs = listOf(
        PevLocation(
            id = "pev-sumauma",
            name = "PEV Parque Estadual Sumaúma",
            neighborhood = "Cidade Nova",
            address = "Av. Noel Nutels, s/n - Cidade Nova, Manaus - AM",
            reference = "Próximo ao Sumaúma Park Shopping",
            coordinates = Coordinates(-3.0384, -59.9928, 510f, 340f),
            acceptedCategories = listOf("plastic", "paper", "glass", "metal", "electronic"),
            openingHours = "Segunda a Sábado, 07:00 às 17:00",
            managedBy = "SEMULSP / SEMA Manaus",
            contactPhone = "(92) 3216-9000"
        ),
        PevLocation(
            id = "pev-bilhares",
            name = "PEV Parque dos Bilhares",
            neighborhood = "São Geraldo / Chapada",
            address = "Av. Constantino Nery, s/n - São Geraldo, Manaus - AM",
            reference = "Entrada da 2ª Etapa, ao lado da ciclovia",
            coordinates = Coordinates(-3.1075, -60.0245, 410f, 620f),
            acceptedCategories = listOf("plastic", "paper", "glass", "metal"),
            openingHours = "Todos os dias, 06:00 às 20:00",
            managedBy = "SEMULSP Coleta Seletiva"
        ),
        PevLocation(
            id = "ecoponto-redencao",
            name = "Ecoponto Municipal Redenção",
            neighborhood = "Redenção / Alvorada",
            address = "Rua Gurupi c/ Av. Des. João Machado - Redenção, Manaus - AM",
            reference = "Ao lado do Centro de Convivência",
            coordinates = Coordinates(-3.0782, -60.0521, 330f, 550f),
            acceptedCategories = listOf("plastic", "paper", "glass", "metal", "electronic", "hazardous"),
            openingHours = "Seg a Sex 08:00 às 16:30",
            managedBy = "Prefeitura de Manaus - SEMULSP"
        ),
        PevLocation(
            id = "ecoponto-coroado",
            name = "Ecoponto Coleta Seletiva Coroado",
            neighborhood = "Coroado",
            address = "Av. Rodrigo Otávio, 2500 - Coroado, Manaus - AM",
            reference = "Em frente ao Campus UFAM",
            coordinates = Coordinates(-3.0991, -59.9782, 670f, 650f),
            acceptedCategories = listOf("plastic", "paper", "glass", "metal", "electronic"),
            openingHours = "Segunda a Sábado, 07:30 às 17:00",
            managedBy = "Cooperativa EcoRecicla Manaus"
        ),
        PevLocation(
            id = "pev-pontanegra",
            name = "PEV Orla da Ponta Negra",
            neighborhood = "Ponta Negra",
            address = "Av. Coronel Teixeira, s/n - Ponta Negra, Manaus - AM",
            reference = "Próximo ao anfiteatro",
            coordinates = Coordinates(-3.0612, -60.0987, 190f, 510f),
            acceptedCategories = listOf("plastic", "glass", "metal", "paper"),
            openingHours = "24 horas",
            managedBy = "SEMULSP / Orla Sustentável"
        ),
        PevLocation(
            id = "pev-adrianopolis",
            name = "PEV Praça N. Sra. de Nazaré",
            neighborhood = "Adrianópolis",
            address = "Av. Mário Ypiranga, 1200 - Adrianópolis, Manaus - AM",
            reference = "Em frente ao Manauara Shopping",
            coordinates = Coordinates(-3.1088, -60.0101, 500f, 610f),
            acceptedCategories = listOf("plastic", "paper", "glass", "metal"),
            openingHours = "Diariamente 07:00 às 19:00",
            managedBy = "SEMULSP Manaus"
        ),
        PevLocation(
            id = "central-taruma",
            name = "Central Logística Reversa Tarumã",
            neighborhood = "Tarumã",
            address = "Av. do Turismo, 4200 - Tarumã, Manaus - AM",
            reference = "Próximo à Estrada do Cetur",
            coordinates = Coordinates(-2.9984, -60.0655, 210f, 350f),
            acceptedCategories = listOf("electronic", "hazardous", "plastic", "metal"),
            openingHours = "Segunda a Sexta, 08:00 às 17:00",
            managedBy = "ABREE Manaus"
        ),
        PevLocation(
            id = "pev-centro-mercado",
            name = "PEV Mercado Adolpho Lisboa",
            neighborhood = "Centro Histórico",
            address = "Rua dos Barés, 46 - Centro, Manaus - AM",
            reference = "Ao lado do porto fluvial",
            coordinates = Coordinates(-3.1415, -60.0242, 420f, 780f),
            acceptedCategories = listOf("plastic", "metal", "glass", "organic"),
            openingHours = "Segunda a Sábado, 06:00 às 18:00",
            managedBy = "SEMULSP / Feirantes Sustentáveis"
        )
    )

    val rewards = listOf(
        PartnerReward(
            id = "rew-1",
            partnerName = "Feira Agroecológica Manaus",
            title = "Desconto de R$ 15 em Cesta Orgânica Regional",
            description = "Válido na feira de produtores rurais sustentáveis no Parque dos Bilhares.",
            pointsCost = 200,
            category = "Alimentação Sustentável",
            discountCode = "ECO-AGRO-MANAUS-15",
            icon = "ShoppingBag"
        ),
        PartnerReward(
            id = "rew-2",
            partnerName = "Livraria Regional Valer Manaus",
            title = "20% OFF em Livros Amazônicos e Educação Ambiental",
            description = "Válido em qualquer unidade física no Centro Histórico de Manaus.",
            pointsCost = 350,
            category = "Cultura & Educação",
            discountCode = "ECO-VALER-AMAZONAS-20",
            icon = "BookOpen"
        ),
        PartnerReward(
            id = "rew-3",
            partnerName = "Café Regional Tapiri Tarumã",
            title = "X-Caboquinho + Suco Natural Grátis",
            description = "Troque seus EcoPontos por um café regional completo à beira do Tarumã.",
            pointsCost = 500,
            category = "Gastronomia Regional",
            discountCode = "ECO-TAPIRI-CABOQUINHO",
            icon = "Coffee"
        )
    )

    val wallpapers = listOf(
        DailyWallpaper(
            id = "amz-teatro-manaus",
            title = "Teatro Amazonas & Praça São Sebastião",
            description = "Patrimônio histórico de Manaus cercado por áreas verdes preservadas.",
            imageUrl = "https://images.unsplash.com/photo-1596484552834-6a58f850e0a1?auto=format&fit=crop&w=1200&q=80",
            themeTag = "Manaus Histórica & Patrimônio",
            photographerOrSource = "Patrimônio Cultural do Amazonas",
            active = true
        ),
        DailyWallpaper(
            id = "amz-rio-negro-aguas",
            title = "Águas Negras do Rio Negro em Manaus",
            description = "Bacia vital que acolhe a cidade de Manaus.",
            imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80",
            themeTag = "Rios de Manaus & Preservação",
            photographerOrSource = "Guia Ambiental Rio Negro",
            active = true
        )
    )

    val quotes = listOf(
        MotivationalQuote(
            id = "quote-1",
            text = "A acessibilidade transforma informação em autonomia.",
            authorOrContext = "Princípio do Design Universal",
            theme = "autonomia",
            active = true
        ),
        MotivationalQuote(
            id = "quote-2",
            text = "Cada escolha correta ajuda a construir uma Manaus mais sustentável.",
            authorOrContext = "EcoAcess Manaus",
            theme = "manaus",
            active = true
        )
    )
}
