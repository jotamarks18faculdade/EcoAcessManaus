package com.jotamarks.ecoacessmanaus

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import com.jotamarks.ecoacessmanaus.ui.EcoAcessApp
import com.jotamarks.ecoacessmanaus.ui.viewmodel.EcoAcessViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: EcoAcessViewModel by viewModels()
    private val hasCameraPermissionState = mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermissionState.value = permissions[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        hasCameraPermissionState.value =
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        if (!hasCameraPermissionState.value) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        setContent {
            EcoAcessApp(
                viewModel = viewModel,
                hasCameraPermission = hasCameraPermissionState.value,
                onRequestCameraPermission = {
                    permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                }
            )
        }
    }
}
