package com.example.dolar.di

import com.example.dolar.data.AmountRecognizer
import com.example.dolar.data.MlKitAmountRecognizer
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RecognitionModule {

    @Binds
    @Singleton
    abstract fun bindAmountRecognizer(impl: MlKitAmountRecognizer): AmountRecognizer

    companion object {
        @Provides
        @Singleton
        fun provideTextRecognizer(): TextRecognizer =
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }
}
