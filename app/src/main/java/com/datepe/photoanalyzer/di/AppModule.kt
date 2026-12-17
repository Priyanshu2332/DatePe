package com.datepe.photoanalyzer.di

import com.datepe.photoanalyzer.data.mapper.PhotoAnalysisMapper
import com.datepe.photoanalyzer.data.repository.ImageProcessor
import com.datepe.photoanalyzer.data.repository.PhotoAnalysisRepositoryImpl
import com.datepe.photoanalyzer.domain.repository.PhotoAnalysisRepository
import com.datepe.photoanalyzer.domain.usecase.AnalyzeProfilePhotoUseCase
import com.datepe.photoanalyzer.domain.usecase.CalculatePhotoScoreUseCase
import com.datepe.photoanalyzer.presentation.analyzer.PhotoAnalyzerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { CalculatePhotoScoreUseCase() }
    single { PhotoAnalysisMapper(get()) }
    single { ImageProcessor(androidContext()) }
    single<PhotoAnalysisRepository> { PhotoAnalysisRepositoryImpl(androidContext(), get(), get()) }
    factory { AnalyzeProfilePhotoUseCase(get()) }
    viewModelOf(::PhotoAnalyzerViewModel)
}
