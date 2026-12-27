package com.pureguard.blocker.di

import com.pureguard.blocker.BuildConfig
import com.pureguard.visualfilter.NoOpVisualFilterEngine
import com.pureguard.visualfilter.TfliteNsfwClassifier
import com.pureguard.visualfilter.VisualFilterEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object VisualFilterBindingModule {
    @Provides @Singleton
    fun provideVisualFilterEngine(tflite: TfliteNsfwClassifier, noOp: NoOpVisualFilterEngine): VisualFilterEngine =
        if (BuildConfig.VISUAL_FILTER_MODULE_ENABLED) tflite else noOp
}
