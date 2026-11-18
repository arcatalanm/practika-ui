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

@Composable
fun SubjectAvatar(name: String, size: Dp = 72.dp) {
    val artwork = subjectIcon(name)
    val shape = RoundedCornerShape(size * 0.28f)
    Box(Modifier.size(size).clip(shape).background(Sky)
        .border(1.dp, Color.Black.copy(alpha = 0.08f), shape), contentAlignment = Alignment.Center) {
        if (artwork != null) Image(painterResource(artwork), null, Modifier.fillMaxSize().padding(size * 0.05f), contentScale = ContentScale.Fit)
        else Icon(Icons.Rounded.School, null, Modifier.size(size * 0.6f), tint = Blue)
    }
}
