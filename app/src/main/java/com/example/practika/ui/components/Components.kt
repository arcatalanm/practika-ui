package com.example.practika.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Ink=Color(0xFF253859)
val Blue=Color(0xFF375CCE)
val Paper=Color(0xFFF7FAFF)
val Muted=Color(0xFF596B84)
val Mint=Color(0xFFE0F4E9)
val Sky=Color(0xFFDFEAFF)

@Composable fun AppCard(modifier: Modifier = Modifier, color: Color = Color.White, onClick: (() -> Unit)? = null, shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(6.dp), content: @Composable ColumnScope.()->Unit) {
    Card(modifier.fillMaxWidth().then(if(onClick!=null) Modifier.clickable(onClick=onClick) else Modifier),shape=shape,colors=CardDefaults.cardColors(containerColor=color,contentColor=Ink)) {
        Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)
    }
}
@Composable fun PageTitle(title: String, subtitle: String = "") {
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(title,fontSize=29.sp,fontWeight=FontWeight.ExtraBold,color=Ink,lineHeight=34.sp)
        if(subtitle.isNotBlank()) Text(subtitle,color=Muted,fontSize=16.sp)
    }
}
@Composable fun Pill(text: String, color: Color = Sky) {
    Surface(color=color,shape=RoundedCornerShape(30.dp)) { Text(text,Modifier.padding(horizontal=12.dp,vertical=7.dp),fontSize=12.sp,fontWeight=FontWeight.Bold,color=Ink) }
}
@Composable fun ActionButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick,Modifier.fillMaxWidth().heightIn(min=56.dp),enabled=enabled,shape=RoundedCornerShape(6.dp)) { Text(label,fontSize=17.sp,fontWeight=FontWeight.ExtraBold) }
}
@Composable fun EmptyCard(title: String, subtitle: String = "", @DrawableRes art: Int? = null, artHeight: Dp = 150.dp) = AppCard {
    if (art != null) Image(painterResource(art), null, Modifier.fillMaxWidth().heightIn(max = artHeight), contentScale = ContentScale.Fit)
    else Icon(Icons.Rounded.AutoStories,null,tint=Blue,modifier=Modifier.size(36.dp))
    Text(title,fontSize=21.sp,fontWeight=FontWeight.Bold)
    if(subtitle.isNotBlank()) Text(subtitle,color=Muted)
}
@Composable fun StateArt(@DrawableRes art: Int, maxHeight: Dp = 190.dp) {
    Image(painterResource(art), null, Modifier.fillMaxWidth().heightIn(max = maxHeight), contentScale = ContentScale.Fit)
}
@Composable fun ExpandCard(title: String, subtitle: String = "", initial: Boolean = false,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(6.dp), content: @Composable ColumnScope.()->Unit) {
    var open by rememberSaveable { mutableStateOf(initial) }
    AppCard(shape = shape) {
        Row(Modifier.fillMaxWidth().clickable { open=!open }.heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title,fontSize=21.sp,fontWeight=FontWeight.Bold);if(subtitle.isNotBlank())Text(subtitle,color=Muted,fontSize=14.sp) }
            Icon(if(open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,if(open) "Cerrar $title" else "Abrir $title",tint=Blue)
        }
        AnimatedVisibility(open) { Column(verticalArrangement=Arrangement.spacedBy(14.dp),content=content) }
    }
}
data class SubjectStyle(val color: Color, val accent: Color, val icon: ImageVector)
fun subjectStyle(name: String): SubjectStyle = when {
    name.contains("matem",true)->SubjectStyle(Color(0xFFE5EDFF),Blue,Icons.Rounded.Calculate)
    name.contains("leng",true)->SubjectStyle(Color(0xFFFFF0DE),Color(0xFF9E5417),Icons.AutoMirrored.Rounded.MenuBook)
    name.contains("cien",true)->SubjectStyle(Mint,Color(0xFF26684C),Icons.Rounded.Science)
    name.contains("hist",true)->SubjectStyle(Color(0xFFEFE7FF),Color(0xFF7040AC),Icons.Rounded.Public)
    else->SubjectStyle(Color(0xFFE1F2F8),Blue,Icons.Rounded.School)
}
