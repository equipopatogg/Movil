package com.pactogg.app.feature.manage.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.pactogg.app.BuildConfig
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.InfoRow
import com.pactogg.app.core.designsystem.Kicker
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.core.designsystem.MakeCard
import com.pactogg.app.core.designsystem.localDate
import com.pactogg.app.feature.connected.presentation.ConnectedState
import com.pactogg.app.feature.manage.domain.ManageRules
import com.pactogg.app.feature.manage.domain.PublicProfile
import com.pactogg.app.ui.theme.PactoCyan

/** Cuenta: contraseña (con la actual), avisos push por tipo, aviso de privacidad y perfil público con logros. */
@Composable
internal fun AccountSection(state: ConnectedState, ui: ManageState, manage: ManageViewModel) {
    val userId = state.account?.id
    LaunchedEffect(userId) { manage.loadAccount(userId) }
    PasswordCard(ui.busy, manage)
    ui.prefs?.let { prefs ->
        MakeCard {
            Kicker("Avisos en el teléfono", PactoCyan)
            ToggleRow("Retos nuevos", prefs.retos, !ui.busy) { on -> manage.togglePreference { it.copy(retos = on) } }
            ToggleRow("Votos del jurado", prefs.votos, !ui.busy) { on ->
                manage.togglePreference { it.copy(votos = on) }
            }
            ToggleRow("Torneos", prefs.torneos, !ui.busy) { on -> manage.togglePreference { it.copy(torneos = on) } }
            ToggleRow("Compromisos", prefs.compromisos, !ui.busy) { on ->
                manage.togglePreference { it.copy(compromisos = on) }
            }
        }
    }
    MakeCard {
        Kicker("Aviso de privacidad", PactoCyan)
        Text("Versión vigente: ${BuildConfig.PRIVACY_VERSION}", style = MaterialTheme.typography.bodySmall)
        MakeButton("Aceptar la versión vigente", ButtonKind.Ghost, enabled = !ui.busy) {
            manage.acceptConsent(BuildConfig.PRIVACY_VERSION)
        }
    }
    ui.profile?.let { ProfileCard(it, ui) }
}

@Composable
private fun PasswordCard(busy: Boolean, manage: ManageViewModel) {
    // remember (no rememberSaveable): las contraseñas no se guardan en el estado del sistema.
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    val mismatch = repeat.isNotEmpty() && repeat != next
    MakeCard {
        Kicker("Cambiar contraseña", PactoCyan)
        SecretInput("Contraseña actual", current, !busy) { current = it.take(128) }
        SecretInput("Contraseña nueva (12 a 128)", next, !busy) { next = it.take(128) }
        SecretInput("Repite la nueva", repeat, !busy) { repeat = it.take(128) }
        if (mismatch) Text("Las contraseñas nuevas no coinciden.", style = MaterialTheme.typography.bodySmall)
        MakeButton("Guardar contraseña", enabled = !busy && current.isNotEmpty() && ManageRules.password(next) &&
            next == repeat && next != current) {
            manage.changePassword(current, next)
            current = ""; next = ""; repeat = ""
        }
    }
}

@Composable
private fun SecretInput(label: String, value: String, enabled: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), singleLine = true, enabled = enabled,
        label = { Text(label) }, visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
}

/** Perfil público (USR-05) y logros (ACH-04): lo mismo que ven tus compañeros de grupo. */
@Composable
internal fun ProfileCard(profile: PublicProfile, ui: ManageState) {
    MakeCard {
        Kicker("Perfil público", PactoCyan)
        Text(profile.nickname, style = MaterialTheme.typography.titleMedium)
        InfoRow("Retos cumplidos", profile.completed.toString())
        InfoRow("Trampas", profile.cheated.toString())
        InfoRow("Racha", profile.streak.toString())
        InfoRow("Trofeos", profile.trophies.toString())
        InfoRow("Índice de Palabra", "${profile.wordIndex} %")
        if (ui.achievements.isEmpty()) {
            Text("Todavía sin logros.", style = MaterialTheme.typography.bodySmall)
        }
        ui.achievements.take(10).forEach { InfoRow(it.name, localDate(it.earnedAt)) }
    }
}
