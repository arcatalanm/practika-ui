package com.example.practika.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.School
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
import com.example.practika.R
import java.text.Normalizer
import java.util.Locale

@Composable
fun SubjectAvatar(name: String, size: Dp = 72.dp) {
    val normalized = Normalizer.normalize(name, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "").lowercase(Locale.ROOT)
    val artwork = when {
        "matem" in normalized -> R.drawable.matematicas
        "leng" in normalized -> R.drawable.lenguaje
        "hist" in normalized || "geograf" in normalized -> R.drawable.historia
        "cien" in normalized -> R.drawable.ciencias
        else -> null
    }
    Box(Modifier.size(size).clip(RoundedCornerShape(4.dp)).background(Sky)
        .border(1.dp, Color.Black.copy(alpha = 0.1f), RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
        if (artwork != null) Image(painterResource(artwork), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Rounded.School, null, Modifier.size(size * 0.6f), tint = Blue)
    }
}
