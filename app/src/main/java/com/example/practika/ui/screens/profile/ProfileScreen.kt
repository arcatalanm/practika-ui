package com.example.practika.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.core.media.ProfilePhoto
import com.example.practika.ui.components.*
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(ui: AppState, vm: ProfileViewModel) {
    val user = ui.user ?: return
    val context = LocalContext.current
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var showPhotoOptions by rememberSaveable { mutableStateOf(false) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) photoUri?.let { vm.uploadPhoto(Uri.parse(it)) }
        else ProfilePhoto.clearCache(context)
        photoUri = null
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::uploadPhoto)
    }

    LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        item { PageTitle("Mi perfil") }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box {
                    ProfileAvatar(vm.repository.mediaUrl(user.imgPerfil), user.nombreCompleto, 120.dp)
                    FilledIconButton(
                        onClick = { showPhotoOptions = true },
                        modifier = Modifier.align(Alignment.BottomEnd).size(48.dp),
                        enabled = !ui.busy,
                        shape = CircleShape
                    ) { Icon(Icons.Rounded.Add, "Cambiar foto de perfil") }
                }
            }
        }
        item {
            Column {
                ProfileField("Nombre completo", user.nombreCompleto)
                val run = user.run.toString().reversed().chunked(3).joinToString(".").reversed()
                ProfileField("RUN", "$run-${user.dv}")
                val section = user.seccion
                val course = if (section == null) "Sin curso asignado"
                    else section.nivelEducativo
                ProfileField("Curso/Año", course)
            }
        }
        item {
            OutlinedButton(onClick = { vm.logout() }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), enabled = !ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null)
                Spacer(Modifier.width(12.dp))
                Text("Cerrar sesión")
            }
        }
    }
    if (showPhotoOptions) {
        AlertDialog(
            onDismissRequest = { showPhotoOptions = false },
            title = { Text("Foto de perfil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionButton("Sacar foto", !ui.busy) {
                        showPhotoOptions = false
                        runCatching {
                            val uri = ProfilePhoto.cameraUri(context)
                            photoUri = uri.toString()
                            camera.launch(uri)
                        }.onFailure {
                            ProfilePhoto.clearCache(context)
                            photoUri = null
                            vm.reportError("No se pudo abrir la cámara. Puedes elegir una foto de la galería.")
                        }
                    }
                    OutlinedButton(onClick = {
                        showPhotoOptions = false
                        runCatching {
                            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }.onFailure {
                            vm.reportError("No se pudo abrir la galería.")
                        }
                    }, modifier = Modifier.fillMaxWidth(), enabled = !ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Elegir de la galería") }
                }
            },
            confirmButton = { TextButton(onClick = { showPhotoOptions = false }, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = Muted, fontSize = 14.sp)
        Text(value, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(color = Muted.copy(alpha = 0.2f))
}
