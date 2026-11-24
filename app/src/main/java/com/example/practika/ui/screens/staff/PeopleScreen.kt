package com.example.practika.ui.screens.staff

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.R
import com.example.practika.data.repository.*
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.*
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.PeopleViewModel

@Composable fun PeopleScreen(ui: AppState, vm: PeopleViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    val people = remember(ui.collection, query) {
        ui.collection.filter { personMatches(it, query) }.sortedBy { it.text("nombreCompleto").lowercase() }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageTitle("Personas", "Asigna una sección a profesores y estudiantes.") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { vm.editEntity("usuarios") }, enabled = !ui.busy, modifier = Modifier.weight(1f).heightIn(min = 56.dp), shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, disabledContainerColor = Color.White)) {
                    Icon(Icons.Rounded.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Crear usuario")
                }
                OutlinedButton({ vm.open(com.example.practika.ui.navigation.Screen.Collection("secciones")) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp), shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, disabledContainerColor = Color.White)) {
                    Text("Administrar secciones", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
        item {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("Buscar por nombre, RUT o correo") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Rounded.Close, "Limpiar búsqueda") } },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    errorContainerColor = Color.White))
        }
        item { Text("Lista de usuarios", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink) }
        if (people.isEmpty() && !ui.busy) item {
            EmptyCard(if (query.isBlank()) "Todavía no hay usuarios" else "No encontramos usuarios",
                if (query.isBlank()) "Crea el primero para comenzar." else "Prueba con otro nombre, RUT o correo.",
                art = if (query.isBlank()) R.drawable.vacio_usuarios else R.drawable.vacio_resultados)
        }
        items(people, key = { it.text("run") }) { person ->
            var expanded by rememberSaveable { mutableStateOf(false) }
            val name = person.text("nombreCompleto").ifBlank {
                listOf("nombre1", "nombre2", "appaterno", "apmaterno").map { person.text(it) }.filter { it.isNotBlank() }.joinToString(" ")
            }
            val run = person.text("run").reversed().chunked(3).joinToString(".").reversed()
            AppCard {
                Row(Modifier.fillMaxWidth().clickable(onClickLabel = if (expanded) "Ocultar acciones" else "Mostrar acciones") { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileAvatar(vm.repository.mediaUrl(person.text("imgPerfil")), name, 64.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Nombre: $name", fontWeight = FontWeight.Bold)
                        Text("RUT: $run-${person.text("dv")}")
                        Text("Correo: ${person.text("email").ifBlank { "Sin correo" }}", style = MaterialTheme.typography.bodyMedium)
                        Text("Rol: ${person.text("rol")}", style = MaterialTheme.typography.bodyMedium, color = Muted)
                    }
                    Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ChevronRight, null, tint = Blue)
                }
                if (expanded) {
                    HorizontalDivider()
                    Pill(if (person.flag("activo")) "Activo" else "Inactivo")
                    person.objectValue("seccion")?.let { Text(it.text("nivelEducativo"), color = Muted) }
                    Row {
                        TextButton({ vm.editEntity("usuarios", person) }, enabled = !ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Editar") }
                        TextButton({ vm.changeState("api/v1/auth/usuarios/${person.text("run")}/estado", !person.flag("activo"), true) }, enabled = !ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) {
                            Text(if (person.flag("activo")) "Desactivar" else "Activar")
                        }
                    }
                    if (person.text("rol") in listOf("PROFESOR", "ESTUDIANTE")) TextButton({ vm.assignSection(person) }, enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Asignar o cambiar sección") }
                    TextButton({ vm.resetPassword(person) }, enabled = !ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Cambiar contraseña") }
                }
            }
        }
    }
}
