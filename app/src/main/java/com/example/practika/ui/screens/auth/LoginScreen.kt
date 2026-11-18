package com.example.practika.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.R
import com.example.practika.ui.components.*

@Composable fun LoginScreen(busy: Boolean, error: String?, login: (String, String) -> Unit) {
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Paper).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).imePadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        Image(painterResource(R.drawable.practika_logo_horizontal), "Practika", Modifier.fillMaxWidth(0.82f).heightIn(max = 112.dp), contentScale = ContentScale.Fit)
        PageTitle("Inicia sesión", "Ingresa con tu correo o RUN para entrar a tu espacio.")
        OutlinedTextField(identifier, { identifier = it }, label = { Text("Correo o RUN") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), enabled = !busy, shape = RoundedCornerShape(16.dp))
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), enabled = !busy,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = { IconButton({ visible = !visible }) {
                Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    if (visible) "Ocultar contraseña" else "Mostrar contraseña")
            } },
            shape = RoundedCornerShape(16.dp))
        if (error != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.panda_dudoso), null, Modifier.size(52.dp), contentScale = ContentScale.Fit)
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
        }
        ActionButton(if (busy) "Ingresando…" else "Ingresar", !busy && identifier.isNotBlank() && password.isNotBlank()) { login(identifier, password) }
        Text("¿Aún no tienes cuenta? Solicita acceso a tu establecimiento.", fontSize = 14.sp, color = Muted)
    }
}
