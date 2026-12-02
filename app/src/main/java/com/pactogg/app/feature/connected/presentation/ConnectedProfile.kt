package com.pactogg.app.feature.connected.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pactogg.app.BuildConfig
import com.pactogg.app.R
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.AvatarBadge
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.LinkCard
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.MakeField
import com.pactogg.app.core.designsystem.MakePage
import com.pactogg.app.core.push.PushCard
import com.pactogg.app.core.security.DeviceIntegrity
import com.pactogg.app.core.designsystem.SectionTitle
import com.pactogg.app.feature.play.presentation.AvatarPicker
import com.pactogg.app.feature.play.presentation.DeleteAccountCard
import com.pactogg.app.feature.connected.domain.Profile
import com.pactogg.app.feature.onboarding.TutorialViewModel
import com.pactogg.app.feature.manage.presentation.ManageSection
import com.pactogg.app.feature.manage.presentation.openManage
import com.pactogg.app.ui.theme.PactoCyan

/** Perfil según la maqueta (`Profile`): identidad, palabra, accesos, privacidad y cierre de sesión. */
@Composable
fun ConnectedProfile(state: ConnectedState, model: ConnectedViewModel) {
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    var privacy by rememberSaveable { mutableStateOf(false) }
    if (confirmLogout) ActionConfirmation("¿Salir de PactoGG?",
        "Tendrás que iniciar sesión de nuevo para entrar a tu cuenta. Tu cuenta no se eliminará.",
        "Cerrar sesión", !state.busy,
        onConfirm = { confirmLogout = false; model.logout() }, onDismiss = { confirmLogout = false })
    MakePage("Tu perfil", "Tu identidad dentro del squad", onBack = { model.back() }) {
        MakeCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AvatarBadge(state.account?.nickname.orEmpty(), state.social.profile?.avatar.orEmpty(),
                    state.social.profile?.avatarUrl, 56)
                Column(Modifier.weight(1f)) {
                    Kicker("Tu identidad gamer", PactoCyan)
                    Text(state.account?.nickname.orEmpty(), style = MaterialTheme.typography.titleLarge)
                    Text(state.account?.email.orEmpty(), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            state.social.profile?.let { AvatarPicker(it, state.busy, model) }
            MakeButton("Actualizar perfil", ButtonKind.Ghost, enabled = !state.busy) { model.loadProfile() }
        }
        if (state.needsVerification()) VerifyEmailCard(state, model)
        state.social.profile?.let { profile ->
            WordCard(profile)
            MakeCard {
                Kicker("Editar apodo")
                MakeField("Nuevo apodo", state.social.editedNickname, model::editNickname,
                    error = state.inlineFeedback(), hint = "De 3 a 24: letras, números, punto, guion o guion bajo.")
                state.social.nicknameNotice?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                MakeButton("Guardar apodo", enabled = !state.busy &&
                    state.social.editedNickname.trim() != profile.account.nickname) { model.saveProfile() }
            }
        }
        SectionTitle("Tu espacio", "Dentro de PactoGG")
        LinkCard("Mis grupos", "Tu squad y sus invitaciones", R.drawable.ic_pacto_users) {
            model.navigate(ConnectedRoute.GROUPS)
        }
        LinkCard("Notificaciones", "Retos, votos y resultados", R.drawable.ic_pacto_bell,
            badge = state.play.unread.takeIf { it > 0 }?.toString()) { model.navigate(ConnectedRoute.NOTIFICATIONS) }
        PushCard()
        LinkCard("Palabra y ranking", "Ranking, libro de compromisos, fama e integridad", R.drawable.ic_pacto_trophy) {
            model.navigate(ConnectedRoute.STANDINGS)
        }
        LinkCard("Cuenta y seguridad", "Contraseña, avisos por tipo, privacidad y logros",
            R.drawable.ic_pacto_user) { model.openManage(ManageSection.ACCOUNT) }
        LinkCard("Privacidad y seguridad", "Cómo se protege tu palabra", R.drawable.ic_pacto_shield) {
            privacy = !privacy
        }
        if (privacy) PrivacyCard()
        val tutorial: TutorialViewModel = viewModel()
        LinkCard("Cómo usar PactoGG", "Tutorial: para qué sirve cada botón", R.drawable.ic_pacto_bolt) {
            if (!state.busy) tutorial.open()
        }
        MakeButton("Cerrar sesión", ButtonKind.Ghost, enabled = !state.busy) { confirmLogout = true }
        DeleteAccountCard(state, model)
    }
}

@Composable
private fun WordCard(profile: Profile) {
    MakeCard {
        Kicker("Índice de palabra")
        Text("Tu palabra tiene valor.", style = MaterialTheme.typography.titleMedium)
        Text("${profile.wordIndex}", style = MaterialTheme.typography.headlineLarge, color = PactoCyan)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat("Cumplidos", profile.completed, Modifier.weight(1f))
            Stat("Trampas", profile.cheated, Modifier.weight(1f))
            Stat("Racha", profile.streak, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat("Trofeos", profile.trophies, Modifier.weight(1f))
            Stat("Grupos", profile.groupsCount, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(label: String, value: Int, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge)
        Kicker(label)
    }
}

/** Resumen de privacidad en el perfil y enlace al aviso completo de la página (requisito 16). */
@Composable
private fun PrivacyCard() {
    MakeCard {
        Text("Los grupos son privados: solo sus miembros pueden consultar sus contratos.",
            style = MaterialTheme.typography.bodySmall)
        Text("El historial de acciones es de solo agregar: los resultados cerrados no se editan.",
            style = MaterialTheme.typography.bodySmall)
        Text("Cerrar sesión borra la sesión de este teléfono; no elimina tu cuenta.",
            style = MaterialTheme.typography.bodySmall)
        val rooted = remember { DeviceIntegrity.current() }
        if (rooted) {
            Text("Este teléfono parece tener root: otras apps podrían leer los datos de PactoGG guardados aquí.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        val links = LocalUriHandler.current
        MakeButton("Ver aviso de privacidad", ButtonKind.Ghost, icon = null) {
            runCatching { links.openUri(BuildConfig.PRIVACY_URL) }
        }
    }
}
