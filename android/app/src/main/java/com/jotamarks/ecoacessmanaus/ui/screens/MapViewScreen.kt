package com.jotamarks.ecoacessmanaus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jotamarks.ecoacessmanaus.domain.graph.ManausGraphRouter
import com.jotamarks.ecoacessmanaus.domain.rules.BusinessRules
import com.jotamarks.ecoacessmanaus.ui.accessibility.TactilePatternBadge
import com.jotamarks.ecoacessmanaus.ui.viewmodel.EcoAcessUiState

@Composable
fun MapViewScreen(
    uiState: EcoAcessUiState,
    onSelectOrigin: (String) -> Unit,
    onSelectPev: (String) -> Unit,
    onSelectAlgorithm: (String) -> Unit,
    onSpeak: (String) -> Unit
) {
    var categoryFilter by remember { mutableStateOf("all") }

    val filteredPevs = remember(uiState.pevs, categoryFilter) {
        if (categoryFilter == "all") uiState.pevs
        else uiState.pevs.filter { it.acceptedCategories.contains(categoryFilter) }
    }
    val selectedPev = uiState.pevs.firstOrNull { it.id == uiState.selectedPevId }
        ?: filteredPevs.firstOrNull()
        ?: uiState.pevs.first()

    val route = uiState.activeRoute

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Mapa & Rotas Inteligentes (Manaus - AM)",
            style = MaterialTheme.typography.titleLarge
        )

        // Algorithm selector (A* vs Dijkstra)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = uiState.routeAlgorithm == "astar",
                onClick = { onSelectAlgorithm("astar") },
                label = { Text("Algoritmo A* (Heurístico)", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = uiState.routeAlgorithm == "dijkstra",
                onClick = { onSelectAlgorithm("dijkstra") },
                label = { Text("Dijkstra (Exato)", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Route, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f)
            )
        }

        // Origin Neighborhood Selector
        Text("Ponto de Partida em Manaus:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ManausGraphRouter.NODES.values.forEach { node ->
                FilterChip(
                    selected = uiState.originNodeId == node.id,
                    onClick = { onSelectOrigin(node.id) },
                    label = { Text(node.neighborhood, fontSize = 11.sp) }
                )
            }
        }

        // Waste category filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                "all" to "Todos PEVs",
                "plastic" to "Plástico (/)",
                "paper" to "Papel (▼)",
                "glass" to "Vidro (▲▼)",
                "metal" to "Metal (▲)",
                "electronic" to "E-Waste",
                "hazardous" to "Perigoso"
            )
            filters.forEach { (id, label) ->
                FilterChip(
                    selected = categoryFilter == id,
                    onClick = { categoryFilter = id },
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }

        // Native Compose Canvas Manaus Graph Map
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1310))
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val mapOffsetX = 120f
                    val mapWidth = 720f
                    val mapOffsetY = 280f
                    val mapHeight = 560f

                    fun toScreen(x: Float, y: Float): Offset {
                        val sx = ((x - mapOffsetX) / mapWidth) * size.width
                        val sy = ((y - mapOffsetY) / mapHeight) * size.height
                        return Offset(sx.coerceIn(16f, size.width - 16f), sy.coerceIn(16f, size.height - 16f))
                    }

                    // Draw all road edges
                    ManausGraphRouter.EDGES.forEach { edge ->
                        val fromNode = ManausGraphRouter.NODES[edge.from]
                        val toNode = ManausGraphRouter.NODES[edge.to]
                        if (fromNode != null && toNode != null) {
                            drawLine(
                                color = Color(0xFF334155),
                                start = toScreen(fromNode.x, fromNode.y),
                                end = toScreen(toNode.x, toNode.y),
                                strokeWidth = 3f
                            )
                        }
                    }

                    // Highlight computed shortest path
                    val pathNodes = route?.nodes.orEmpty()
                    for (i in 0 until pathNodes.size - 1) {
                        val a = toScreen(pathNodes[i].x, pathNodes[i].y)
                        val b = toScreen(pathNodes[i + 1].x, pathNodes[i + 1].y)
                        drawLine(
                            color = Color(0xFF10B981),
                            start = a,
                            end = b,
                            strokeWidth = 7f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                        )
                    }

                    // Draw neighborhood nodes
                    ManausGraphRouter.NODES.values.forEach { node ->
                        val pt = toScreen(node.x, node.y)
                        val isOrigin = node.id == uiState.originNodeId
                        val isTarget = node.id == BusinessRules.getPevGraphNodeId(selectedPev.id)
                        val isOnPath = pathNodes.any { it.id == node.id }

                        val circleColor = when {
                            isOrigin -> Color(0xFFF59E0B)
                            isTarget -> Color(0xFF10B981)
                            isOnPath -> Color(0xFF34D399)
                            else -> Color(0xFF64748B)
                        }
                        drawCircle(
                            color = circleColor,
                            radius = if (isOrigin || isTarget) 13f else 7f,
                            center = pt
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("● Origem", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("● Destino PEV", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("-- Rota Ótima", color = Color(0xFF34D399), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Route Summary + Turn-by-Turn Instructions
        if (route != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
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
                            Text(selectedPev.name, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text(
                                text = "${route.totalDistanceKm} km • ~${route.estimatedMinutes} min via ${uiState.routeAlgorithm.uppercase()}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                val text = "Rota para ${selectedPev.name}. Distância ${route.totalDistanceKm} quilômetros, tempo estimado ${route.estimatedMinutes} minutos. " +
                                    route.instructions.joinToString(" ") { it.instruction }
                                onSpeak(text)
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Ouvir rota")
                        }
                    }

                    Text(
                        text = "${selectedPev.address} • ${selectedPev.openingHours}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    route.instructions.forEach { step ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${step.step}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "${step.instruction} (${step.distanceKm} km)",
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // PEV Selection List
        Text(
            text = "Pontos de Entrega Voluntária (${filteredPevs.size})",
            style = MaterialTheme.typography.titleMedium
        )

        filteredPevs.forEach { pev ->
            val isSelected = pev.id == selectedPev.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPev(pev.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(pev.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            text = pev.neighborhood,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(pev.address, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Horário: ${pev.openingHours}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    val firstCat = pev.acceptedCategories.firstOrNull()
                    if (firstCat != null) {
                        TactilePatternBadge(
                            categoryApi = firstCat,
                            showColorAdd = uiState.accessibility.showColorAddSymbols,
                            showPattern = uiState.accessibility.showTexturePatterns
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
