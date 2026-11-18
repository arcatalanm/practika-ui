package com.example.practika.ui.screens.staff
import com.example.practika.ui.components.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.forms.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.R
import com.example.practika.data.repository.*
import com.example.practika.ui.viewmodel.*

@Composable fun CatalogScreen(vm: ManagementViewModel) {
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { PageTitle("Configuración académica","Prepara las asignaturas y sus objetivos de aprendizaje.") }
        items(listOf("asignaturas","objetivos")) { kind -> AppCard(onClick={vm.open(Screen.Collection(kind))}) { Text(collectionTitle(kind),fontSize=22.sp,fontWeight=FontWeight.Bold);Text("Administrar →",color=Blue) } }
    }
}
@Composable fun CollectionScreen(kind: String,ui: AppState,vm: ManagementViewModel) {
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { PageTitle(collectionTitle(kind),"${ui.collection.size} registros") }
        item { ActionButton("+ Crear",!ui.busy){vm.editEntity(kind)} }
        if(ui.collection.isEmpty()&&!ui.busy)item { EmptyCard("Todavía no hay registros","Crea el primero para comenzar.", art = R.drawable.vacio_contenido) }
        items(ui.collection) { item ->
            val title=when(kind){"usuarios"->item.text("nombreCompleto");"secciones"->item.text("nivelEducativo");"objetivos"->"${item.text("codigo")} · ${item.text("descripcion")}";else->item.text("nombre")}
            val id=item.text(if(kind=="usuarios")"run" else "id")
            val path="${collectionPath(kind)}/$id"
            AppCard {
                Text(title,fontSize=20.sp,fontWeight=FontWeight.Bold)
                if(kind=="usuarios"){Text(item.text("email"),color=Muted);Pill(item.text("rol"))}
                if(kind!="objetivos")Pill(if(item.flag("activo"))"Activo" else "Inactivo")
                Row { TextButton({vm.editEntity(kind,item)},enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Editar")}
                    if(kind!="objetivos")TextButton({vm.changeState("$path/estado",!item.flag("activo"),kind in listOf("usuarios","secciones"))},enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text(if(item.flag("activo"))"Desactivar" else "Activar")}
                }
                if(kind=="usuarios")TextButton({vm.resetPassword(item)}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Cambiar contraseña")}
                if(kind=="objetivos")TextButton({vm.confirmDelete("objetivo",path)}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Eliminar objetivo")}
            }
        }
    }
}

