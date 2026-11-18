package com.example.practika

import com.example.practika.data.model.Subject
import com.example.practika.ui.navigation.*
import org.junit.Assert.*
import org.junit.Test

class UtpNavigationTest {
    @Test fun utpHasOnlyHomeSubjectsAndProfile() {
        val tabs = navigationTabs("UTP")
        assertEquals(listOf(Screen.Home, Screen.Subjects, Screen.Profile), tabs.map { it.screen })
        assertEquals(listOf("Inicio", "Contenido", "Mi perfil"), tabs.map { it.label })
    }

    @Test fun subjectAndUnitRemainInsideTheSubjectsTab() {
        val subjects = navigationTabs("UTP")[1]
        assertTrue(subjects.contains(Screen.SubjectDetail(Subject(4, "Ciencias"))))
        assertTrue(subjects.contains(Screen.UnitContent(3, Subject(4, "Ciencias"), 7)))
        assertFalse(subjects.contains(Screen.Profile))
    }

    @Test fun teacherKeepsReviewAndCommentToolsInsideCourses() {
        val tabs = navigationTabs("PROFESOR")
        assertEquals(listOf(Screen.Home,Screen.Courses,Screen.Profile),tabs.map { it.screen })
        assertTrue(tabs[1].contains(Screen.CourseReviews(7)))
    }
}
