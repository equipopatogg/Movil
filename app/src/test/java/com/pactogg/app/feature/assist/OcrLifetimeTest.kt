package com.pactogg.app.feature.assist

import com.pactogg.app.feature.assist.data.awaitOcrCompletion
import com.pactogg.app.testing.UnitChecks
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.experimental.categories.Category

@Category(UnitChecks::class)
class OcrLifetimeTest {
    @Test fun leavingDuringReadKeepsNativeResourcesUntilCallback() = runTest {
        var releases = 0
        lateinit var finish: (String) -> Unit
        val reading = launch(start = CoroutineStart.UNDISPATCHED) {
            awaitOcrCompletion({ releases++ }) { finish = it }
        }
        reading.cancel()
        assertEquals(0, releases)
        finish("3 - 1")
        reading.join()
        assertEquals(1, releases)
    }
}
