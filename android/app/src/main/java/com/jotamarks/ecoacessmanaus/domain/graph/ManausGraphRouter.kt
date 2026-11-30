package com.jotamarks.ecoacessmanaus.domain.graph

import com.jotamarks.ecoacessmanaus.domain.model.GraphEdge
import com.jotamarks.ecoacessmanaus.domain.model.GraphNode
import com.jotamarks.ecoacessmanaus.domain.model.RouteInstruction
import com.jotamarks.ecoacessmanaus.domain.model.RoutePath
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Motor nativo de Teoria dos Grafos em Kotlin (Algoritmos de Dijkstra e A*)
 * sobre a malha viária urbana de Manaus - AM.
 */
object ManausGraphRouter {

    val NODES: Map<String, GraphNode> = mapOf(
        "centro" to GraphNode("centro", "Centro Histórico (Adolpho Lisboa)", 420f, 780f, "Centro"),
        "praca14" to GraphNode("praca14", "Praça 14 / Cachoeirinha", 490f, 740f, "Praça 14"),
        "bilhares" to GraphNode("bilhares", "Parque dos Bilhares (São Geraldo)", 410f, 620f, "São Geraldo"),
        "adrianopolis" to GraphNode("adrianopolis", "Adrianópolis / Mário Ypiranga", 500f, 610f, "Adrianópolis"),
        "parque10" to GraphNode("parque10", "Parque 10 de Novembro (CSU)", 520f, 530f, "Parque 10"),
        "flores" to GraphNode("flores", "Flores / Torquato Tapajós", 440f, 490f, "Flores"),
        "redencao" to GraphNode("redencao", "Redenção / Alvorada", 330f, 550f, "Redenção"),
        "pontanegra" to GraphNode("pontanegra", "Ponta Negra (Coronel Teixeira)", 190f, 510f, "Ponta Negra"),
        "taruma" to GraphNode("taruma", "Tarumã (Av. do Turismo)", 210f, 350f, "Tarumã"),
        "cidadenova" to GraphNode("cidadenova", "Cidade Nova (Parque Sumaúma)", 510f, 340f, "Cidade Nova"),
        "aleixo" to GraphNode("aleixo", "Aleixo / Ephigênio Salles (V8)", 590f, 590f, "Aleixo"),
        "coroado" to GraphNode("coroado", "Coroado / UFAM (Rodrigo Otávio)", 670f, 650f, "Coroado"),
        "jorgeteixeira" to GraphNode("jorgeteixeira", "Jorge Teixeira / Grande Vitória", 780f, 430f, "Jorge Teixeira")
    )

    val EDGES: List<GraphEdge> = listOf(
        GraphEdge("centro", "praca14", 2.1, "Av. Sete de Setembro / Castelo Branco"),
        GraphEdge("centro", "bilhares", 3.4, "Av. Constantino Nery"),
        GraphEdge("praca14", "adrianopolis", 2.8, "Av. Maceió"),
        GraphEdge("bilhares", "adrianopolis", 1.9, "Rua Djalma Batista / Maromba"),
        GraphEdge("bilhares", "redencao", 3.6, "Av. Desembargador João Machado"),
        GraphEdge("bilhares", "flores", 3.2, "Av. Djalma Batista"),
        GraphEdge("adrianopolis", "parque10", 2.3, "Av. Mário Ypiranga Monteiro"),
        GraphEdge("adrianopolis", "aleixo", 2.5, "Av. Ephigênio Salles (V8)"),
        GraphEdge("redencao", "pontanegra", 4.8, "Av. Coronel Teixeira"),
        GraphEdge("redencao", "flores", 2.7, "Av. Prof. Nilton Lins"),
        GraphEdge("pontanegra", "taruma", 5.9, "Av. do Turismo"),
        GraphEdge("taruma", "cidadenova", 7.2, "Av. Santos Dumont / Torquato"),
        GraphEdge("flores", "cidadenova", 4.5, "Av. Torquato Tapajós / Max Teixeira"),
        GraphEdge("parque10", "cidadenova", 5.1, "Av. Timbiras"),
        GraphEdge("parque10", "aleixo", 2.4, "Av. Paraíba / Morada do Sol"),
        GraphEdge("aleixo", "coroado", 3.1, "Av. André Araújo"),
        GraphEdge("praca14", "coroado", 4.2, "Av. Rodrigo Otávio"),
        GraphEdge("cidadenova", "jorgeteixeira", 6.8, "Av. Camapuã / Noel Nutels"),
        GraphEdge("coroado", "jorgeteixeira", 7.5, "Av. Cosme Ferreira / Autaz Mirim")
    )

    private fun heuristicDistance(a: GraphNode, b: GraphNode): Double {
        val dx = (a.x - b.x).toDouble()
        val dy = (a.y - b.y).toDouble()
        return (sqrt(dx * dx + dy * dy) / 100.0) * 1.5
    }

    fun calculateShortestPath(
        startNodeId: String,
        targetNodeId: String,
        algorithm: String = "astar"
    ): RoutePath? {
        val start = NODES[startNodeId] ?: return null
        val target = NODES[targetNodeId] ?: return null

        val adj = mutableMapOf<String, MutableList<GraphEdge>>()
        NODES.keys.forEach { adj[it] = mutableListOf() }
        EDGES.forEach { edge ->
            adj[edge.from]?.add(edge)
            adj[edge.to]?.add(GraphEdge(edge.to, edge.from, edge.distanceKm, edge.streetName))
        }

        if (startNodeId == targetNodeId) {
            return RoutePath(
                nodes = listOf(start),
                totalDistanceKm = 0.1,
                estimatedMinutes = 2,
                instructions = listOf(
                    RouteInstruction(
                        step = 1,
                        instruction = "Você já está nas imediações de ${start.name}. Descarte seguro a poucos passos.",
                        street = start.neighborhood,
                        distanceKm = 0.1,
                        icon = "check"
                    )
                )
            )
        }

        val gScore = NODES.keys.associateWith { Double.POSITIVE_INFINITY }.toMutableMap()
        val fScore = NODES.keys.associateWith { Double.POSITIVE_INFINITY }.toMutableMap()
        val previousNode = mutableMapOf<String, String?>()
        val streetUsed = mutableMapOf<String, String>()
        val openSet = mutableSetOf(startNodeId)
        val closedSet = mutableSetOf<String>()

        gScore[startNodeId] = 0.0
        fScore[startNodeId] = if (algorithm == "astar") heuristicDistance(start, target) else 0.0

        while (openSet.isNotEmpty()) {
            val current = openSet.minByOrNull { fScore[it] ?: Double.POSITIVE_INFINITY } ?: break
            if (current == targetNodeId) break

            openSet.remove(current)
            closedSet.add(current)

            for (edge in adj[current].orEmpty()) {
                if (closedSet.contains(edge.to)) continue
                val tentativeG = (gScore[current] ?: Double.POSITIVE_INFINITY) + edge.distanceKm
                if (tentativeG < (gScore[edge.to] ?: Double.POSITIVE_INFINITY)) {
                    previousNode[edge.to] = current
                    streetUsed[edge.to] = edge.streetName
                    gScore[edge.to] = tentativeG
                    val h = if (algorithm == "astar") {
                        heuristicDistance(NODES.getValue(edge.to), target)
                    } else 0.0
                    fScore[edge.to] = tentativeG + h
                    openSet.add(edge.to)
                }
            }
        }

        val finalDist = gScore[targetNodeId] ?: Double.POSITIVE_INFINITY
        if (finalDist.isInfinite()) return null

        val pathNodes = mutableListOf<GraphNode>()
        var curr: String? = targetNodeId
        while (curr != null) {
            NODES[curr]?.let { pathNodes.add(0, it) }
            curr = previousNode[curr]
        }

        val roundedDist = (finalDist * 10.0).roundToInt() / 10.0
        val estimatedMinutes = max(5, ((roundedDist / 22.0) * 60.0).roundToInt() + 2)

        val instructions = mutableListOf<RouteInstruction>()
        for (i in 0 until pathNodes.size - 1) {
            val from = pathNodes[i]
            val to = pathNodes[i + 1]
            val street = streetUsed[to.id] ?: "Via de Acesso Local"
            val dist = adj[from.id]?.firstOrNull { it.to == to.id }?.distanceKm ?: 1.2
            instructions.add(
                RouteInstruction(
                    step = i + 1,
                    instruction = if (i == 0) {
                        "Partida de ${from.name}: siga pela $street em direção a ${to.neighborhood}."
                    } else {
                        "Continue pela $street até atingir ${to.name}."
                    },
                    street = street,
                    distanceKm = dist,
                    icon = if (i == 0) "navigation" else "arrow"
                )
            )
        }

        instructions.add(
            RouteInstruction(
                step = instructions.size + 1,
                instruction = "Chegada ao Ponto de Entrega Voluntária: ${target.name}. Baias acessíveis disponíveis.",
                street = target.neighborhood,
                distanceKm = 0.1,
                icon = "check"
            )
        )

        return RoutePath(
            nodes = pathNodes,
            totalDistanceKm = roundedDist,
            estimatedMinutes = estimatedMinutes,
            instructions = instructions
        )
    }
}
