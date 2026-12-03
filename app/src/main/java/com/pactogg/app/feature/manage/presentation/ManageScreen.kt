package com.pactogg.app.feature.manage.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.MakePage
import com.pactogg.app.core.designsystem.SafetyNote
import com.pactogg.app.feature.connected.presentation.ConnectedRoute
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.feature.connected.presentation.ConnectedViewModel
import com.pactogg.app.feature.connected.presentation.back
import com.pactogg.app.ui.theme.PactoOrange
import kotlinx.coroutines.flow.update

/** Abre la gestión de cuenta, grupo, reto o torneo (spec PL-16). */
fun ConnectedViewModel.openManage(section: ManageSection) {
    if (state.value.busy) return
    navigate(ConnectedRoute.MANAGE)
    mutable.update { it.copy(manageSection = section.name) }
}

/** Pantalla de regreso según lo que se estaba administrando. */
internal fun manageReturn(section: String): ConnectedRoute = when (section) {
    ManageSection.GROUP.name -> ConnectedRoute.MEMBERS
    ManageSection.CONTRACT.name -> ConnectedRoute.CONTRACT
    ManageSection.TOURNAMENT.name -> ConnectedRoute.TOURNAMENT_PLAY
    else -> ConnectedRoute.PROFILE
}

private fun closedRoute(section: ManageSection): ConnectedRoute = when (section) {
    ManageSection.GROUP -> ConnectedRoute.GROUPS
    ManageSection.CONTRACT -> ConnectedRoute.BOARD
    ManageSection.TOURNAMENT -> ConnectedRoute.TOURNAMENTS
    ManageSection.ACCOUNT -> ConnectedRoute.PROFILE
}

/** Título y subtítulo de la página según lo que se administra. */
private fun manageTitle(section: ManageSection, state: ConnectedState): Pair<String, String> = when (section) {
    ManageSection.ACCOUNT -> "Cuenta y seguridad" to "Contraseña, avisos, privacidad y logros"
    ManageSection.GROUP -> "Administrar grupo" to (state.group?.name ?: "Tu grupo")
    ManageSection.CONTRACT -> "Gestionar reto" to (state.contract?.game ?: "Reto")
    ManageSection.TOURNAMENT -> "Gestionar torneo" to (state.play.tournament?.game ?: "Torneo")
}

@Composable
fun ManageScreen(state: ConnectedState, model: ConnectedViewModel) {
    val context = "${state.account?.id}:${state.group?.id}:${state.manageSection}"
    androidx.compose.runtime.key(context) { ScopedManageScreen(state, model) }
}

@Composable
private fun ScopedManageScreen(state: ConnectedState, model: ConnectedViewModel) {
    val parent = checkNotNull(androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner.current)
        as androidx.lifecycle.HasDefaultViewModelProviderFactory
    val owner = androidx.compose.runtime.remember { object : androidx.lifecycle.ViewModelStoreOwner {
        override val viewModelStore = androidx.lifecycle.ViewModelStore()
    } }
    androidx.compose.runtime.DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    val manage: ManageViewModel = viewModel(viewModelStoreOwner = owner,
        factory = parent.defaultViewModelProviderFactory,
        extras = parent.defaultViewModelCreationExtras)
    val ui by manage.state.collectAsStateWithLifecycle()
    val section = ManageSection.entries.firstOrNull { it.name == state.manageSection } ?: ManageSection.ACCOUNT
    LaunchedEffect(ui.closed) {
        if (ui.closed) {
            val message = ui.notice
            model.navigate(closedRoute(section))
            if (message != null) model.mutable.update { it.copy(notice = message) }
            manage.consumeClosed()
        }
    }
    LaunchedEffect(section) { manage.dismissMessages() }
    val (title, subtitle) = manageTitle(section, state)
    MakePage(title, subtitle, onBack = { model.back() }) {
        ManageMessages(ui, manage)
        when (section) {
            ManageSection.ACCOUNT -> AccountSection(state, ui, manage)
            ManageSection.GROUP -> GroupSection(state, ui, manage)
            ManageSection.CONTRACT -> ContractSection(state, ui, manage)
            ManageSection.TOURNAMENT -> TournamentSection(state, ui, manage)
        }
    }
}

@Composable
private fun ManageMessages(ui: ManageState, manage: ManageViewModel) {
    ui.notice?.let { SafetyNote(it) }
    ui.error?.let { message ->
        MakeCard(accent = PactoOrange) {
            Kicker("No se pudo completar", PactoOrange)
            Text(message, style = MaterialTheme.typography.bodyMedium)
            MakeButton("Entendido", ButtonKind.Ghost, icon = null) { manage.dismissMessages() }
        }
    }
}

/** Renglón con interruptor (avisos y código de invitación). */
@Composable
internal fun ConfirmWriteDialog(resource: String, title: String, message: String, label: String, enabled: Boolean,
    close: () -> Unit, write: () -> Unit) {
    val pending = androidx.compose.runtime.remember(resource) { ConfirmedWrite(write) }
    androidx.compose.runtime.DisposableEffect(pending) { onDispose { pending.dismiss() } }
    com.pactogg.app.feature.connected.presentation.ActionConfirmation(title, message, label, enabled,
        onConfirm = { pending.confirm(); close() }, onDismiss = { pending.dismiss(); close() })
}

@Composable
internal fun ToggleRow(label: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}
