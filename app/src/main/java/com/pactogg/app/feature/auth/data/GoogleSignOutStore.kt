package com.pactogg.app.feature.auth.data

import com.pactogg.app.feature.auth.domain.SessionStore

/**
 * Al borrar la sesión local (cerrar sesión, eliminar cuenta o sesión vencida) también se olvida la cuenta de Google
 * elegida, para que el siguiente "Continuar con Google" vuelva a mostrar el selector de cuentas.
 */
class GoogleSignOutStore(private val delegate: SessionStore, private val forgetGoogle: () -> Unit) :
    SessionStore by delegate {
    override fun clear() {
        delegate.clear()
        runCatching(forgetGoogle)
    }
}
