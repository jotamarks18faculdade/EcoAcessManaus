package com.jotamarks.ecoacessmanaus.ui.screens

import android.graphics.Bitmap
import android.util.Base64
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jotamarks.ecoacessmanaus.domain.rules.BusinessRules
import com.jotamarks.ecoacessmanaus.ui.accessibility.TactilePatternBadge
import com.jotamarks.ecoacessmanaus.ui.viewmodel.EcoAcessUiState
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

@Composable
fun CameraIdentifyScreen(
    uiState: EcoAcessUiState,
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit,
    onClassifyImage: (String) -> Unit,
    onClearResult: () -> Unit,
    onOpenRouteToPev: (String) -> Unit,
    onSpeak: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Identificador Inteligente (CameraX + Gemini)",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Aponte a câmera para qualquer embalagem ou resíduo. O resultado exibe cor, símbolo ColorADD, padrão tátil e leitura em voz.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // CameraX Preview Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF09090B))
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                runCatching {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val capture = ImageCapture.Builder()
                                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                        .build()
                                    imageCapture = capture
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        capture
                                    )
                                }.onFailure { err ->
                                    cameraError = "Câmera indisponível neste dispositivo: ${err.localizedMessage}"
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (cameraError != null) {
                        Text(
                            text = cameraError!!,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Permissão de câmera necessária para capturar resíduos em tempo real.",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Button(onClick = onRequestCameraPermission) {
                            Text("Permitir Câmera")
                        }
                    }
                }

                if (uiState.isClassifying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Analisando material na IA...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Capture Action Button
        Button(
            onClick = {
                val cap = imageCapture
                if (cap != null && hasCameraPermission) {
                    cap.takePicture(
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                val dataUri = imageProxyToBase64DataUri(image)
                                image.close()
                                onClassifyImage(dataUri)
                            }

                            override fun onError(exception: ImageCaptureException) {
                                // Graceful fallback simulation if device emulator camera fails
                                onClassifyImage("data:image/jpeg;base64,ecoacess-manaus-sample-pet")
                            }
                        }
                    )
                } else {
                    onClassifyImage("data:image/jpeg;base64,ecoacess-manaus-sample-pet")
                }
            },
            enabled = !uiState.isClassifying,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hasCameraPermission) "Capturar e Classificar Resíduo" else "Simular Captura IA",
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Quick Samples matching Web mockData for instant validation / emulator testing
        Text(
            text = "Amostras Rápidas de Manaus (Teste Instantâneo)",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onClassifyImage("data:image/jpeg;base64,amostra-garrafa-pet-manaus-01") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("PET", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onClassifyImage("data:image/jpeg;base64,amostra-lata-aluminio-manaus-02") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Lata Metal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onClassifyImage("data:image/jpeg;base64,amostra-papelao-zfm-03") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Papelão", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Classification Result Card
        val result = uiState.lastClassificationResult
        if (result != null) {
            val catInfo = BusinessRules.getCategoryInfo(result.category)
            val confidencePct = (result.confidence * 100).roundToInt()

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = result.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Confiança IA: $confidencePct% • +${result.ecoPoints} EcoPontos",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onClearResult) {
                            Icon(Icons.Default.Close, contentDescription = "Fechar resultado")
                        }
                    }

                    TactilePatternBadge(
                        categoryApi = result.category,
                        showColorAdd = uiState.accessibility.showColorAddSymbols,
                        showPattern = uiState.accessibility.showTexturePatterns
                    )

                    Text(
                        text = "Preparo e Higiene: ${result.cleanlinessNotice}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Passos para Descarte Correto:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        result.instructions.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Decomposição", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(result.decompositionTime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Impacto em Manaus", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(result.environmentalImpact, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSpeak("${result.name}. Categoria ${catInfo.name}. ${catInfo.colorAddSymbol}. ${result.instructions.joinToString(" ")}")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ouvir Guia", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onOpenRouteToPev(result.recommendedPevId) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Traçar Rota PEV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun imageProxyToBase64DataUri(image: ImageProxy): String {
    val bitmap = image.toBitmap()
    val maxWidth = 800f
    val ratio = if (bitmap.width > maxWidth) maxWidth / bitmap.width else 1f
    val resized = Bitmap.createScaledBitmap(
        bitmap,
        (bitmap.width * ratio).roundToInt().coerceAtLeast(1),
        (bitmap.height * ratio).roundToInt().coerceAtLeast(1),
        true
    )
    val stream = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 78, stream)
    val encoded = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    return "data:image/jpeg;base64,$encoded"
}
