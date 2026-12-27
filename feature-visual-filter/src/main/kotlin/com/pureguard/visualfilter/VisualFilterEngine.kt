package com.pureguard.visualfilter

import android.graphics.Bitmap

data class VisualClassification(
    val isExplicit: Boolean,
    val confidence: Float,
    val modelAvailable: Boolean
)

interface VisualFilterEngine {
    fun initialize(): Boolean
    fun classify(frame: Bitmap): VisualClassification
    fun release()
}
