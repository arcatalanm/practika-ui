package com.example.practika

import com.example.practika.data.model.Subject
import com.example.practika.ui.navigation.*
import org.junit.Assert.*
import org.junit.Test

class UtpNavigationTest {
    @Test fun utpHasOnlyHomeCoursesAndProfile() {
        val tabs = navigationTabs("UTP")
        assertEquals(listOf(Screen.Home, Screen.Courses, Screen.Profile), tabs.map { it.screen })
        assertEquals(listOf("Inicio", "Cursos", "Mi perfil"), tabs.map { it.label })
    }

    @Test fun courseAndUnitRemainInsideTheCoursesTab() {
        val courses = navigationTabs("UTP")[1]
        assertTrue(courses.contains(Screen.CourseDetail(7)))
        assertTrue(courses.contains(Screen.UnitContent(3, Subject(4, "Ciencias"), 7)))
        assertFalse(courses.contains(Screen.Profile))
    }

    @Test fun teacherKeepsReviewAndCommentToolsInsideCourses() {
        val tabs = navigationTabs("PROFESOR")
        assertEquals(listOf(Screen.Home,Screen.Courses,Screen.Profile),tabs.map { it.screen })
        assertTrue(tabs[1].contains(Screen.CourseReviews(7)))
        assertTrue(tabs[1].contains(Screen.CourseObservations(7)))
    }
}
