package com.pactogg.app.feature.auth.logout

import com.pactogg.app.feature.auth.data.GoogleSignOutStore
import com.pactogg.app.feature.auth.domain.Session
import com.pactogg.app.feature.auth.domain.SessionStore
import com.pactogg.app.testing.UnitChecks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** AUTH-04: al cerrar sesión también se olvida la cuenta de Google para poder entrar con otra. */
@Category(UnitChecks::class)
class GoogleSignOutStoreTest {
    private class MemoryStore : SessionStore {
        var saved: Session? = null
        var clears = 0
        override fun read(): Session? = saved
        override fun write(session: Session) { saved = session }
        override fun clear() { saved = null; clears++ }
    }

    @Test fun AUTH_04_clearingTheSessionForgetsTheGoogleAccount() {
        val memory = MemoryStore()
        var forgotten = 0
        val store = GoogleSignOutStore(memory) { forgotten++ }

        store.clear()

        assertEquals(1, memory.clears)
        assertEquals(1, forgotten)
        assertNull(store.read())
    }

    @Test fun AUTH_04_googleFailureNeverBlocksTheLocalLogout() {
        val memory = MemoryStore()
        val store = GoogleSignOutStore(memory) { error("Google no disponible") }

        store.clear()

        assertTrue(memory.clears == 1)
    }
}
