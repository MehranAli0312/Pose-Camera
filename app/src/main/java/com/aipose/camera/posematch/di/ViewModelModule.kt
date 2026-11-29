package com.aipose.camera.posematch.di

import com.aipose.camera.posematch.data.pose.PoseFrameAnalyzer
import com.aipose.camera.posematch.ui.vm.ConnectivityViewModel
import com.aipose.camera.posematch.ui.vm.CameraSettingsViewModel
import com.aipose.camera.posematch.ui.vm.CaptureAlbumViewModel
import com.aipose.camera.posematch.ui.vm.SettingsViewModel
import com.aipose.camera.posematch.ui.vm.CollectionsViewModel
import com.aipose.camera.posematch.ui.vm.ProgressViewModel
import com.aipose.camera.posematch.ui.vm.AchievementsViewModel
import com.aipose.camera.posematch.ui.vm.HomeViewModel
import com.aipose.camera.posematch.ui.vm.LanguageViewModel
import com.aipose.camera.posematch.ui.vm.PhotoEditViewModel
import com.aipose.camera.posematch.ui.vm.PhotoSuccessViewModel
import com.aipose.camera.posematch.ui.vm.PoseAlbumViewModel
import com.aipose.camera.posematch.ui.vm.PoseCameraViewModel
import com.aipose.camera.posematch.ui.vm.ProViewModel
import com.aipose.camera.posematch.ui.vm.RateUsViewModel
import com.aipose.camera.posematch.ui.vm.SplashViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    factory { PoseFrameAnalyzer(get()) }

    viewModel { SplashViewModel(get(), get(), get()) }
    viewModel { ConnectivityViewModel(get()) }
    single { LanguageViewModel(get()) }
    single { RateUsViewModel(get()) }
    viewModel {
        ProViewModel(
            subscriptionUseCase = get(),
            remoteConfigStore = get(),
            purchaseLauncher = get(),
            trackEventUseCase = get(),
        )
    }
    viewModel { HomeViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { PoseAlbumViewModel(get(), get(), get(), get(), get()) }
    viewModel { CollectionsViewModel(androidContext(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { CaptureAlbumViewModel(androidContext(), get(), get()) }
    viewModel { PhotoEditViewModel(get(), get(), get(), get()) }
    viewModel { PhotoSuccessViewModel(get(), get(), get()) }
    viewModel { CameraSettingsViewModel(get()) }
    viewModel { SettingsViewModel(get(), get(), get(), get()) }
    viewModel { ProgressViewModel(get(), get(), get()) }
    viewModel { AchievementsViewModel(get(), get(), get(), get()) }
    viewModel {
        PoseCameraViewModel(
            poseLibraryUseCase = get(),
            poseMatchUseCase = get(),
            captureUseCase = get(),
            cameraSettingsUseCase = get(),
            photoEditUseCase = get(),
            poseLockUseCase = get(),
            poseFrameAnalyzer = get(),
            trackEventUseCase = get(),
            poseAnalyticsUseCase = get(),
        )
    }
}
