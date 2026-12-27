package com.pureguard.visualfilter

import android.graphics.Bitmap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoOpVisualFilterEngine @Inject constructor() : VisualFilterEngine {
    override fun initialize(): Boolean = false
    override fun classify(frame: Bitmap): VisualClassification =
        VisualClassification(isExplicit = false, confidence = 0f, modelAvailable = false)
    override fun release() = Unit
}
