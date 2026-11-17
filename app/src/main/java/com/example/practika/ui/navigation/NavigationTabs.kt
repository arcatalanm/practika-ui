package com.example.practika.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

data class NavigationTab(val screen: Screen, val label: String, val icon: ImageVector)

fun navigationTabs(role: String): List<NavigationTab> {
    val home = NavigationTab(Screen.Home, "Inicio", Icons.Rounded.Home)
    val profile = NavigationTab(Screen.Profile, "Mi perfil", Icons.Rounded.Person)
    val courses = NavigationTab(Screen.Courses, "Asignaturas", Icons.AutoMirrored.Rounded.MenuBook)
    return when (role) {
        "ADMIN" -> listOf(home, NavigationTab(Screen.Collection("usuarios"), "Personas", Icons.Rounded.Groups), profile)
        "UTP" -> listOf(home, NavigationTab(Screen.Subjects, "Contenido", Icons.AutoMirrored.Rounded.MenuBook), profile)
        "PROFESOR", "ESTUDIANTE" -> listOf(home, courses, profile)
        else -> listOf(home, profile)
    }
}

fun NavigationTab.contains(screen: Screen): Boolean = this.screen == screen ||
    (this.screen == Screen.Collection("usuarios") && screen == Screen.Collection("secciones")) ||
    (this.screen == Screen.Subjects && (screen is Screen.SubjectDetail || screen is Screen.SubjectRoster || screen is Screen.UnitContent || screen is Screen.EvaluationDetail || screen is Screen.EvaluationDraft || screen is Screen.MaterialDetail || screen == Screen.Catalog || screen is Screen.Collection)) ||
    (this.screen == Screen.Courses && (screen is Screen.CourseDetail || screen is Screen.UnitContent ||
        screen is Screen.CourseRoster || screen is Screen.CourseReviews || screen is Screen.EvaluationDetail || screen is Screen.MaterialDetail))
