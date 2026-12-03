package com.pactogg.app.feature.assist.data

import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.pactogg.app.feature.assist.domain.ScoreParser
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.withContext

/**
 * PL-14 (ML): reconocimiento de texto de ML Kit con el modelo incluido en la app.
 */
class MlKitScoreReader {
    suspend fun read(jpeg: ByteArray): Pair<Int, Int>? = withContext(Dispatchers.Default) {
        val copy = jpeg.copyOf()
        val bitmap = BitmapFactory.decodeByteArray(copy, 0, copy.size)
        copy.fill(0)
        if (bitmap == null) return@withContext null
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val text = awaitOcrCompletion(release = {
            try { recognizer.close() } finally { bitmap.recycle() }
        }) { complete ->
            recognizer.process(InputImage.fromBitmap(bitmap, 0)).addOnCompleteListener { task ->
                complete(if (task.isSuccessful) task.result.text else "")
            }
        }
        ScoreParser.parse(text)
    }
}

internal suspend fun awaitOcrCompletion(release: () -> Unit, start: ((String) -> Unit) -> Unit): String = try {
    suspendCoroutine { continuation -> start { continuation.resume(it) } }
} finally {
    release()
}
