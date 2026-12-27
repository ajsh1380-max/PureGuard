package com.pureguard.visualfilter

import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TfliteNsfwClassifier @Inject constructor(
    @ApplicationContext private val context: Context
) : VisualFilterEngine {

    private var interpreter: Interpreter? = null
    private val processor = ImageProcessor.Builder()
        .add(ResizeOp(INPUT_SIZE, INPUT_SIZE, ResizeOp.ResizeMethod.BILINEAR))
        .build()

    override fun initialize(): Boolean {
        if (interpreter != null) return true
        return runCatching {
            val buffer = FileUtil.loadMappedFile(context, MODEL_ASSET)
            val opts = Interpreter.Options().apply { numThreads = 2 }
            interpreter = Interpreter(buffer, opts)
            true
        }.getOrDefault(false)
    }

    override fun classify(frame: Bitmap): VisualClassification {
        val engine = interpreter ?: return VisualClassification(false, 0f, modelAvailable = false)
        val tensorImage = processor.process(TensorImage.fromBitmap(frame))
        val output = Array(1) { FloatArray(NUM_CLASSES) }
        engine.run(tensorImage.buffer, output)
        val scores = output[0]
        val explicitScore = (scores.getOrElse(1) { 0f } + scores.getOrElse(3) { 0f }).coerceIn(0f, 1f)
        return VisualClassification(
            isExplicit = explicitScore >= THRESHOLD,
            confidence = explicitScore,
            modelAvailable = true
        )
    }

    override fun release() {
        interpreter?.close()
        interpreter = null
    }

    companion object {
        private const val MODEL_ASSET = "nsfw_mobilenet.tflite"
        private const val INPUT_SIZE = 224
        private const val NUM_CLASSES = 5
        private const val THRESHOLD = 0.72f
    }
}
