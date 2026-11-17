package com.example.practika
import com.example.practika.ui.components.*

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable fun DevelopmentConnectionGate(content: @Composable ()->Unit) {
    val context=LocalContext.current
    val permission="android.permission.ACCESS_LOCAL_NETWORK"
    var granted by remember { mutableStateOf(!BuildConfig.DEBUG || Build.VERSION.SDK_INT<37 || ContextCompat.checkSelfPermission(context,permission)==PackageManager.PERMISSION_GRANTED) }
    val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted=it }
    if(granted)content() else Scaffold(topBar = { PractikaTopBar() }, containerColor = Paper) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).padding(24.dp),verticalArrangement=Arrangement.Center) {
            PageTitle("Conexión de prueba","Android necesita permiso para conectar esta versión de desarrollo con tu computador.")
            Spacer(Modifier.height(24.dp));ActionButton("Permitir conexión de prueba"){request.launch(permission)}
        }
    }
}
