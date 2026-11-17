package com.example.practika.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*

data class MenuAction(val label: String, val onClick: () -> Unit)

@Composable
fun ActionsMenu(description: String, enabled: Boolean = true, actions: List<MenuAction>) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, enabled = enabled) {
            Icon(Icons.Rounded.MoreVert, description, tint = Blue)
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            actions.forEach { action ->
                DropdownMenuItem(text = { Text(action.label) }, onClick = { expanded = false; action.onClick() })
            }
        }
    }
}
