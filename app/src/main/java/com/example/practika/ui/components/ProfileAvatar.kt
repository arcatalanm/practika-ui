package com.example.practika.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.practika.R

/** La silueta también aparece mientras carga la foto o si no se puede descargar. */
@Composable
fun ProfileAvatar(photoUrl: String?, name: String, size: Dp = 56.dp, mascot: Boolean = false) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(Sky)
            .border(1.dp, Color.Black.copy(alpha = 0.1f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (mascot) Image(painterResource(R.drawable.panda_alegre), null, Modifier.fillMaxSize().padding(size * 0.04f), contentScale = ContentScale.Fit)
        else Icon(Icons.Rounded.Person, null, Modifier.size(size * 0.65f), tint = Blue)
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(photoUrl, "Foto de $name", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}
