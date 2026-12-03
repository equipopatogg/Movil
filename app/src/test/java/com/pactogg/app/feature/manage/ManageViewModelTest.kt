package com.pactogg.app.feature.manage

import com.pactogg.app.core.network.PactoApi
import com.pactogg.app.core.session.SessionManager
import com.pactogg.app.feature.auth.domain.Session
import com.pactogg.app.feature.auth.domain.SessionStore
import com.pactogg.app.feature.manage.data.ApiManageRepository
import com.pactogg.app.feature.manage.data.ManageApi
import com.pactogg.app.feature.manage.domain.ManageRules
import com.pactogg.app.feature.manage.presentation.ManageViewModel
import com.pactogg.app.feature.manage.presentation.ManageSection
import com.pactogg.app.testing.UnitChecks
import java.lang.reflect.Proxy
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category

/** PL-16: pruebas de regresión de ManageViewModel (validación local antes de la red y reglas de negocio). */
@OptIn(ExperimentalCoroutinesApi::class)
@Category(UnitChecks::class)
class ManageViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var sessions: SessionManager
    private lateinit var manage: ApiManageRepository
    private lateinit var model: ManageViewModel

    private val handlers = mutableMapOf<String, (Array<out Any?>) -> Any?>()
    private val calls = mutableListOf<String>()

    private val accountId = "111111111111111111111111"
    private val groupId = "222222222222222222222222"
    private val contractId = "333333333333333333333333"

    @Before
    fun setup() = runBlocking {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
        val store = object : SessionStore {
            override fun read() = null
            override fun write(session: Session) = Unit
            override fun clear() = Unit
        }
        val pactoApi = proxy<PactoApi>()
        sessions = SessionManager(pactoApi, store)

        val manageApi = proxy<ManageApi>()
        manage = ApiManageRepository(manageApi, sessions)

        model = ManageViewModel(manage, sessions)
    }

    @After
    fun cleanup() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    private inline fun <reified T> proxy(): T = Proxy.newProxyInstance(T::class.java.classLoader,
        arrayOf(T::class.java)) { _, method, arguments ->
        calls += method.name
        try {
            handlers[method.name]?.invoke(arguments ?: emptyArray()) ?: error("Unexpected ${method.name}")
        } catch (error: Exception) {
            val continuation = arguments?.lastOrNull() as? kotlin.coroutines.Continuation<Any?> ?: throw error
            continuation.resumeWith(Result.failure(error))
            kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
        }
    } as T

    @Test
    fun PL_16_changePasswordRejectsSamePasswordLocally() = runTest(dispatcher) {
        model.changePassword("misma contraseña larga", "misma contraseña larga")
        runCurrent()
        assertFalse(model.state.value.busy)
        assertNotNull(model.state.value.error)
        assertEquals(0, calls.count { it == "changePassword" })
    }

    @Test
    fun PL_16_changePasswordRejectsShortPasswordLocally() = runTest(dispatcher) {
        model.changePassword("actual larga de prueba", "corta")
        runCurrent()
        assertFalse(model.state.value.busy)
        assertNotNull(model.state.value.error)
        assertEquals(0, calls.count { it == "changePassword" })
    }

    @Test
    fun PL_16_acceptConsentValidatesVersionBeforeNetwork() = runTest(dispatcher) {
        model.acceptConsent("")
        runCurrent()
        assertFalse(model.state.value.busy)
        assertEquals(0, calls.count { it == "consent" })

        model.acceptConsent("x".repeat(21))
        runCurrent()
        assertFalse(model.state.value.busy)
        assertEquals(0, calls.count { it == "consent" })
    }

    @Test
    fun PL_16_dismissMessagesClearsErrorAndNotice() = runTest(dispatcher) {
        model.changePassword("misma contraseña larga", "misma contraseña larga")
        runCurrent()
        assertNotNull(model.state.value.error)

        model.dismissMessages()
        assertNull(model.state.value.error)
        assertNull(model.state.value.notice)
    }

    @Test
    fun PL_16_manageSectionEnumHasAllSections() {
        assertEquals(4, ManageSection.entries.size)
        assertTrue(ManageSection.entries.any { it == ManageSection.ACCOUNT })
        assertTrue(ManageSection.entries.any { it == ManageSection.GROUP })
        assertTrue(ManageSection.entries.any { it == ManageSection.CONTRACT })
        assertTrue(ManageSection.entries.any { it == ManageSection.TOURNAMENT })
    }

    @Test
    fun PL_16_manageRulesAreConsistent() {
        assertTrue(ManageRules.IdPattern.matchEntire("a".repeat(24)) != null)
        assertFalse(ManageRules.IdPattern.matchEntire("../../admin") != null)
        assertEquals(setOf(4, 8, 16), ManageRules.TournamentSizes)
        assertEquals(setOf("dismiss", "remove_content"), ManageRules.ReportActions)
        assertEquals(setOf("evidence", "comment"), ManageRules.ContentTypes)
    }
}
