package com.example.practika.ui.navigation

import com.example.practika.data.model.*

sealed interface Screen {
    data object Home : Screen
    data object Courses : Screen
    data object Profile : Screen
    data object Catalog : Screen
    data object Subjects : Screen
    data object Reviews : Screen
    data class SubjectDetail(val subject: Subject) : Screen
    data class SubjectRoster(val subject: Subject) : Screen
    data class EvaluationDraft(val unit: UnitInfo) : Screen
    data class UnitContent(val id: Int, val subject: Subject,val idCursoPortal: Int? = null) : Screen
    data class CourseReviews(val id: Int) : Screen
    data class CourseRoster(val id: Int) : Screen
    data class Collection(val kind: String) : Screen
    data class CourseDetail(val id: Int) : Screen
    data class EvaluationDetail(val item: Evaluation, val test: Boolean, val unitTitle: String, val number: Int, val unitId: Int = 0) : Screen
    data class MaterialDetail(val material: Material) : Screen
}
