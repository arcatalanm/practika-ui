package com.example.practika.ui.screens.staff

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.R
import com.example.practika.data.model.Evaluation
import com.example.practika.ui.components.*

@Composable
internal fun TeacherEvaluationCard(
    evaluation: Evaluation,
    test: Boolean,
    selected: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    val ready = evaluation.estadoActivo && evaluation.preguntas.isNotEmpty() && evaluation.idEvaluacion != null
    AppCard(shape = RoundedCornerShape(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).background(if (test) Mint else Sky, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Image(painterResource(if (test) R.drawable.ic_prueba else R.drawable.ic_actividad), null, Modifier.size(34.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (test) "Prueba" else "Actividad", color = Muted, style = MaterialTheme.typography.labelMedium)
                Text(evaluation.titulo, color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${evaluation.preguntas.size} preguntas", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        Pill(if (selected) "Seleccionada para la sección" else if (ready) "Sin seleccionar" else "En preparación", if (selected) Mint else Sky)
        if (!ready) Text(
            if (selected) "La versión seleccionada sigue disponible. UTP debe preparar el contenido antes de que puedas actualizarla."
            else "Podrás seleccionarla cuando UTP la active y agregue sus preguntas.",
            color = Muted, style = MaterialTheme.typography.bodySmall
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onOpen, enabled = enabled, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)) {
                Text("Ver preguntas")
            }
            Button(onSelect, enabled = enabled && ready, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
                Text(if (selected) "Actualizar versión" else "Seleccionar")
            }
        }
        if (selected) TextButton(onRemove, enabled = enabled, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text("Retirar de la sección")
        }
    }
}
