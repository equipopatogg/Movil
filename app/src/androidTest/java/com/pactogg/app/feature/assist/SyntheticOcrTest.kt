package com.pactogg.app.feature.assist

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.pactogg.app.feature.assist.data.MlKitScoreReader
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SyntheticOcrTest {
    @Test fun readsLocallyDrawnFinalScore() = runBlocking {
        val image = Bitmap.createBitmap(800, 220, Bitmap.Config.ARGB_8888)
        val jpeg = try {
            val canvas = Canvas(image)
            canvas.drawColor(Color.WHITE)
            val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 96f }
            canvas.drawText("FINAL  3 - 1", 50f, 148f, ink)
            ByteArrayOutputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 95, it); it.toByteArray() }
        } finally { image.recycle() }
        assertEquals(3 to 1, MlKitScoreReader().read(jpeg))
    }
}
