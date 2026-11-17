package com.example.practika.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Reserved for the identifying images that will be supplied later.
@Composable
fun SubjectImageSpace(modifier: Modifier = Modifier) {
    Box(modifier.aspectRatio(1f).background(Color.White, RoundedCornerShape(4.dp))
        .border(1.dp, Color.Black.copy(alpha = 0.1f), RoundedCornerShape(4.dp)))
}

@Composable
fun SubjectOverview(name: String, description: String? = null, section: String = "") {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PageTitle(name, section)
        Card(shape = RoundedCornerShape(6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Ink),
            modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SubjectImageSpace(Modifier.width(88.dp))
                    Text("Descripción general de la asignatura", modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                description?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge, color = Muted)
                }
            }
        }
    }
}

@Composable
fun LearningUnitCard(title: String, description: String,
    content: @Composable ColumnScope.() -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(shape = RoundedCornerShape(6.dp), colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Ink),
        modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().clickable(
            role = Role.Button,
            onClickLabel = if (expanded) "Cerrar unidad" else "Abrir unidad"
        ) { expanded = !expanded }.semantics {
            stateDescription = if (expanded) "Expandida" else "Contraída"
        }.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                SubjectImageSpace(Modifier.width(88.dp))
                Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
            }
            if (description.isNotBlank()) Text(description, style = MaterialTheme.typography.bodyLarge, color = Muted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = Blue)
            }
        }
        if (expanded) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        }
    }
}

