package com.example.practika.ui
import com.example.practika.ui.components.*
import com.example.practika.ui.navigation.*
import com.example.practika.ui.forms.*
import com.example.practika.ui.screens.student.*
import com.example.practika.ui.screens.staff.*
import com.example.practika.ui.screens.auth.*
import com.example.practika.ui.screens.profile.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practika.R
import com.example.practika.ui.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun PractikaApp(vm: PractikaViewModel = viewModel()) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val primary = listOf(Screen.Home, Screen.Courses, Screen.Profile, Screen.Subjects, Screen.Collection("usuarios"))
    val quizActive = ui.user?.rol == "ESTUDIANTE" && ui.screen is Screen.EvaluationDetail && ui.editing
    Scaffold(containerColor = Paper, topBar = {
        if (!quizActive) PractikaTopBar(onBack = if (ui.user != null && ui.screen !in primary) ({ vm.back() }) else null)
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) { PractikaContent(vm) }
    }
    if(ui.confirmDiscardQuestion) AlertDialog(onDismissRequest={vm.keepEditingQuestion()},
        title={Text("¿Salir sin guardar la pregunta?")},
        text={Text("Todavía hay cambios en esta pregunta. Puedes volver a editarla o descartarlos para salir.")},
        confirmButton={TextButton({vm.discardQuestionAndLeave()}) {Text("Descartar y salir")}},
        dismissButton={TextButton({vm.keepEditingQuestion()}) {Text("Seguir editando")}})
}

@Composable private fun PractikaContent(vm: PractikaViewModel) {
    val ui by vm.state.collectAsStateWithLifecycle()
    val sessionToken by vm.repository.session.token.collectAsStateWithLifecycle()
    val snackbar=remember { SnackbarHostState() }
    val holder=rememberSaveableStateHolder()
    LaunchedEffect(ui.message) { ui.message?.let { snackbar.showSnackbar(it);vm.dismissMessage() } }
    if(ui.restoring) {
        Box(Modifier.fillMaxSize().background(Color.White))
        return
    }
    if(ui.user==null) {
        if(sessionToken!=null) {
            if (ui.busy || ui.error == null) {
                Box(Modifier.fillMaxSize().background(Color.White))
                return
            }
            Column(Modifier.fillMaxSize().background(Paper).safeDrawingPadding().padding(24.dp),verticalArrangement=Arrangement.Center) {
                StateArt(R.drawable.error_timeout)
                PageTitle("Conectemos con tu aula",ui.error.orEmpty())
                Spacer(Modifier.height(24.dp));ActionButton("Volver a conectar",!ui.busy){vm.retry()}
                TextButton({vm.logout()},enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Entrar con otra cuenta")}
            }
        } else LoginScreen(ui.busy,ui.error,vm.auth::login)
        return
    }
    val role=ui.user!!.rol
    val full=ui.screen is Screen.EvaluationDetail || ui.screen is Screen.EvaluationDraft || ui.screen is Screen.MaterialDetail
    val primary=listOf(Screen.Home,Screen.Courses,Screen.Profile,Screen.Subjects,Screen.Collection("usuarios"))
    val tabs = navigationTabs(role)
    BackHandler(ui.screen!=Screen.Home) { vm.back() }
    Scaffold(containerColor=Paper,snackbarHost={SnackbarHost(snackbar)},bottomBar={if(!full && (ui.screen in primary || role in listOf("UTP", "PROFESOR", "ESTUDIANTE"))) NavigationBar(containerColor=Color.White) {
        tabs.forEach { tab -> val (screen,label,icon) = tab; NavigationBarItem(selected=tab.contains(ui.screen),onClick={vm.open(screen,root=true)},icon={Icon(icon,label)},label={Text(label,fontSize=11.sp)},colors=NavigationBarItemDefaults.colors(indicatorColor=Sky,selectedIconColor=Blue,selectedTextColor=Blue)) }
    }}) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).background(if (ui.busy) Color.White else Paper).widthIn(max=850.dp)) {
            if(ui.error!=null && ui.form==null && !ui.busy) AppCard(Modifier.padding(horizontal=16.dp,vertical=8.dp),color=Color(0xFFFFEAEF)) {
                Text(ui.error!!,color=MaterialTheme.colorScheme.error);Row { TextButton({vm.retry()},enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Reintentar")};TextButton({vm.dismissError()}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Cerrar") } }
            }
            if (!ui.busy || ui.form != null || (role=="UTP" && (ui.screen is Screen.EvaluationDetail || ui.screen is Screen.EvaluationDraft))) holder.SaveableStateProvider(screenKey(ui.screen)) {
                when(val screen=ui.screen) {
                    Screen.Home -> HomeScreen(ui, vm.repository.mediaUrl(ui.user?.imgPerfil),
                        onPeople = { vm.open(Screen.Collection("usuarios"), root = true) },
                        onReviews = { vm.open(Screen.Reviews) }, onWeatherRefresh = { vm.home.loadWeather() })
                    Screen.Courses -> CoursesScreen(ui,vm.courses)
                    Screen.Profile -> ProfileScreen(ui,vm.profile)
                    is Screen.CourseDetail -> CourseScreen(ui,vm.course)
                    is Screen.EvaluationDetail -> EvaluationScreen(screen,ui,vm.evaluation)
                    is Screen.EvaluationDraft -> EvaluationEditorScreen(Screen.EvaluationDetail(com.example.practika.data.model.Evaluation(),ui.evaluationSetup?.test==true,screen.unit.titulo,1,screen.unit.id),ui,vm.evaluation)
                    is Screen.MaterialDetail -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { PageTitle(screen.material.titulo ?: "Mi material");MaterialContent(screen.material,vm.repository) }
                    Screen.Catalog -> CatalogScreen(vm.management)
                    Screen.Subjects -> SubjectsScreen(ui,vm.subjects)
                    is Screen.SubjectDetail -> SubjectUnitsScreen(screen.subject,ui,vm.subjects)
                    is Screen.UnitContent -> UnitContentScreen(screen,ui,vm.unitContent)
                    is Screen.Collection -> if (screen.kind == "usuarios") PeopleScreen(ui,vm.people) else CollectionScreen(screen.kind,ui,vm.management)
                    is Screen.CourseReviews -> ReviewsScreen(ui,vm.reviews)
                    Screen.Reviews -> ReviewsScreen(ui,vm.reviews)
                    is Screen.CourseRoster -> CourseRosterScreen(ui,vm.roster)
                    is Screen.SubjectRoster -> CourseRosterScreen(ui,vm.roster)
                }
            }
        }
    }
    ui.form?.let { FormDialog(it,ui.busy,ui.error,vm::closeForm,vm::saveForm) }
    if (ui.submitSuccess) SubmitSuccessDialog(onDone = {
        vm.evaluation.dismissSubmitSuccess()
        vm.back()
    })
}

private fun screenKey(screen: Screen): String = when(screen) {
    is Screen.SubjectRoster->"subject-roster:${screen.subject.id}"
    is Screen.EvaluationDraft->"evaluation-draft:${screen.unit.id}"
    is Screen.SubjectDetail->"subject:${screen.subject.id}";is Screen.UnitContent->"unit:${screen.id}:${screen.idCursoPortal}"
    is Screen.CourseReviews->"reviews:${screen.id}"
    is Screen.CourseRoster->"roster:${screen.id}";is Screen.CourseDetail->"course:${screen.id}";is Screen.EvaluationDetail->"evaluation:${screen.item.idEvaluacionAsignada}:${screen.test}:${screen.item.id}"
    is Screen.MaterialDetail->"material:${screen.material.id}";is Screen.Collection->"collection:${screen.kind}";else->screen.toString()
}

