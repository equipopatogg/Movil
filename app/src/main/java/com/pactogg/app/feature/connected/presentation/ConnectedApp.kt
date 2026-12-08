package com.pactogg.app.feature.connected.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pactogg.app.R
import com.pactogg.app.core.designsystem.LinkCard
import com.pactogg.app.core.offline.OfflineBanner
import com.pactogg.app.feature.auth.presentation.AccessEvent
import com.pactogg.app.feature.auth.presentation.AccessScreen
import com.pactogg.app.feature.demo.presentation.DemoScreen
import com.pactogg.app.feature.onboarding.TutorialOverlay
import com.pactogg.app.feature.onboarding.TutorialViewModel

@Composable
fun ConnectedApp(model: ConnectedViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    SafeAppContent {
        ConnectedBody(state, model)
        AppFeedback(state, model::dismissError, model::dismissNotice)
    }
}

@Composable
private fun ConnectedBody(state: ConnectedState, model: ConnectedViewModel) {
    if (state.restoring) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (state.account == null) {
        SignedOut(state, model)
        return
    }
    PushEffects(model)
    // PL-15: tutorial encima de la app la primera vez en este teléfono (y desde Perfil · Cómo usar PactoGG).
    // Se abre sobre Inicio para señalar los botones reales.
    val tutorial: TutorialViewModel = viewModel()
    val showTutorial by tutorial.visible.collectAsStateWithLifecycle()
    LaunchedEffect(showTutorial) {
        if (showTutorial && state.route != ConnectedRoute.HOME) model.navigate(ConnectedRoute.HOME)
    }
    Box(Modifier.fillMaxSize()) {
        SignedIn(state, model)
        if (showTutorial) TutorialOverlay(tutorial)
    }
}

@Composable
private fun SignedIn(state: ConnectedState, model: ConnectedViewModel) {
    BackHandler(state.route != ConnectedRoute.HOME || state.selectedTournament != null) {
        if (state.selectedTournament != null) model.tournament(null) else model.back()
    }
    Scaffold(topBar = {
        AppHeader(state, model)
    }, bottomBar = { ConnectedNavigation(state.route, state.busy, model::navigate) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            OfflineBanner()
            Box(Modifier.weight(1f)) { ConnectedContent(state, model) }
        }
    }
}

/** Sin sesión: acceso o la demo guiada (PL-07). La demo es local y no toca el ViewModel. */
@Composable
private fun SignedOut(state: ConnectedState, model: ConnectedViewModel) {
    var demo by rememberSaveable { mutableStateOf(false) }
    if (demo) {
        DemoScreen(onExit = { demo = false }, onRegister = {
            demo = false
            if (!state.access.registering) model.access(AccessEvent.SwitchMode)
        })
        return
    }
    AccessScreen(state.access.copy(loading = state.busy), model::access,
        fieldError = state.inlineFeedback(), fieldErrorCode = state.diagnostic?.code) {
        if (state.access.registering) state.social.nicknameNotice?.let { Text(it) }
        if (!state.access.registering) PasswordRecovery(state, model)
        GoogleAccess(state, model)
        if (!state.access.registering) LinkCard("Probar la demo interactiva",
            "2 minutos · Sin registro · Sin dinero real",
            R.drawable.ic_pacto_bolt) { if (!state.busy) demo = true }
    }
}

@Composable
private fun ConnectedContent(state: ConnectedState, model: ConnectedViewModel) {
    when (state.route) {
        ConnectedRoute.HOME -> ConnectedHome(state, model)
        ConnectedRoute.GROUPS -> ConnectedGroups(state, model)
        ConnectedRoute.MEMBERS -> ConnectedMembers(state, model)
        ConnectedRoute.BOARD -> ConnectedBoard(state, model)
        ConnectedRoute.CREATE -> ConnectedCreate(state, model)
        ConnectedRoute.CONTRACT -> ConnectedContract(state, model)
        ConnectedRoute.EVIDENCE -> ConnectedEvidence(state, model)
        ConnectedRoute.TOURNAMENTS -> ConnectedTournaments(state, model)
        ConnectedRoute.PROFILE -> ConnectedProfile(state, model)
        ConnectedRoute.MANAGE -> com.pactogg.app.feature.manage.presentation.ManageScreen(state, model)
        else -> com.pactogg.app.feature.play.presentation.PlayContent(state, model)
    }
}

@Composable
fun SafeAppContent(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            Box(Modifier.fillMaxSize().testTag("safe-app-content"), content = content)
        }
    }
}
