package com.pactogg.app.feature.manage.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pactogg.app.core.designsystem.ButtonKind
import com.pactogg.app.core.designsystem.MakeButton
import com.pactogg.app.feature.connected.domain.Group
import com.pactogg.app.feature.connected.presentation.ConnectedState

/** MEM-07: quien creó el grupo (el líder). El servidor lo dice en owner_id; solo se pide si eres administrador. */
internal fun isOwner(state: ConnectedState, ui: ManageState): Boolean =
    ui.groupInfo?.ownerId?.takeIf { it.isNotBlank() } == state.account?.id

/** MEM-07: el líder no puede irse sin dejar a alguien a cargo; elige a quién y sale en el mismo paso. */
@Composable
internal fun HeirDialog(state: ConnectedState, group: Group, ui: ManageState, manage: ManageViewModel,
    onDismiss: () -> Unit) {
    val members = state.social.members.items.filter { it.id != state.account?.id }
    var heir by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = { if (!ui.busy) onDismiss() },
        title = { Text("¿A quién le dejas el grupo?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Eres el líder. Elige quién se queda a cargo; después sales del grupo, tus retos abiertos se " +
                    "cancelan y tus fianzas regresan.", style = MaterialTheme.typography.bodySmall)
                if (members.isEmpty()) {
                    Text("No hay nadie más en el grupo. Si quieres irte, elimina el grupo.",
                        style = MaterialTheme.typography.bodySmall)
                }
                members.forEach { member ->
                    MakeButton(if (heir == member.id) "✓ ${member.nickname}" else member.nickname,
                        if (heir == member.id) ButtonKind.Primary else ButtonKind.Ghost, enabled = !ui.busy) {
                        heir = member.id
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !ui.busy && heir != null, onClick = {
                heir?.let { manage.leaveAsOwner(group.id, it) }
                onDismiss()
            }) { Text("Pasar y salir") }
        },
        dismissButton = { TextButton(enabled = !ui.busy, onClick = onDismiss) { Text("Cancelar") } })
}
