package com.pactogg.app.feature.connected.data

import com.pactogg.app.core.network.PactoApi
import com.pactogg.app.core.session.SessionManager
import com.pactogg.app.feature.auth.domain.Session
import com.pactogg.app.feature.auth.domain.SessionStore
import com.pactogg.app.feature.connected.domain.Challenge
import com.pactogg.app.testing.UnitChecks
import java.lang.reflect.Proxy
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.experimental.categories.Category

/** Validación del repositorio de fotos: MIME, tamaño y ausencia de sesión antes de HTTP.
 * No ejercita Photo Picker, permisos Android ni la selección visual de una imagen. */
@Category(UnitChecks::class)
class PhotoSelectionTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: ApiProductRepository

    private val handlers = mutableMapOf<String, (Array<out Any?>) -> Any?>()
    private val calls = mutableListOf<String>()

    private val contract = Challenge("333333333333333333333333", "222222222222222222222222",
        "Halo", "Win", "Reward", "2099-11-10T00:00:00Z", 25, "open",
        "444444444444444444444444", "member", "111111111111111111111111", version = 7)

    @Before
    fun setup() = runBlocking {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
        val store = object : SessionStore {
            override fun read() = null
            override fun write(session: Session) = Unit
            override fun clear() = Unit
        }
        val api = proxy<PactoApi>()
        val sessions = SessionManager(api, store)
        repository = ApiProductRepository(api, sessions)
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
    fun P4_allowedPhotoTypesOnlySafeImageTypes() {
        assertEquals(setOf("image/jpeg", "image/png", "image/webp"),
            ApiProductRepository.AllowedPhotoTypes)
        // No tipos ejecutables, documentos ni audio/video
        assertFalse(ApiProductRepository.AllowedPhotoTypes.any { it.contains("script") ||
            it.contains("application") || it.contains("video") || it.contains("audio") })
    }

    @Test
    fun P4_maxPhotoBytesIsFiveMegabytes() {
        assertEquals(5 * 1024 * 1024, ApiProductRepository.MaxPhotoBytes)
    }

    @Test
    fun P4_rejectsEmptyPhotoLocally() = runTest(dispatcher) {
        val error = runCatching { repository.sendPhoto(contract, byteArrayOf(), "image/jpeg") }
            .exceptionOrNull()
        assertTrue("debe rechazar foto vacía localmente", error is IllegalArgumentException)
        assertEquals(0, calls.count { it == "photo" })
    }

    @Test
    fun P4_rejectsOversizedPhotoLocally() = runTest(dispatcher) {
        val error = runCatching { repository.sendPhoto(contract,
            ByteArray(ApiProductRepository.MaxPhotoBytes + 1), "image/jpeg") }
            .exceptionOrNull()
        assertTrue("debe rechazar foto demasiado grande localmente", error is IllegalArgumentException)
        assertEquals(0, calls.count { it == "photo" })
    }

    @Test
    fun P4_rejectsUnsupportedMimeTypeLocally() = runTest(dispatcher) {
        val error = runCatching { repository.sendPhoto(contract, byteArrayOf(1, 2, 3), "application/x-sh") }
            .exceptionOrNull()
        assertTrue("debe rechazar tipo MIME no soportado localmente", error is IllegalArgumentException)
        assertEquals(0, calls.count { it == "photo" })
    }

    @Test
    fun P4_rejectsExecutableMimeTypeLocally() = runTest(dispatcher) {
        val error = runCatching { repository.sendPhoto(contract, byteArrayOf(1, 2, 3), "image/svg+xml") }
            .exceptionOrNull()
        assertTrue("debe rechazar SVG localmente", error is IllegalArgumentException)
        assertEquals(0, calls.count { it == "photo" })
    }

    @Test
    fun P4_acceptedPhotoTypesPassLocalValidation() = runTest(dispatcher) {
        for (mime in ApiProductRepository.AllowedPhotoTypes) {
            val error = runCatching { repository.sendPhoto(contract, byteArrayOf(1, 2, 3), mime) }
                .exceptionOrNull()
            // Puede fallar por falta de sesión (401) pero no por validación local de tipo/tamaño
            if (error is IllegalArgumentException) {
                throw AssertionError("tipo $mime no debería fallar validación local")
            }
        }
        assertEquals(0, calls.count { it == "photo" })
    }
}
