package com.aipose.camera.posematch.di

import com.aipose.camera.posematch.domain.engagement.EngagementNotificationPicker
import com.aipose.camera.posematch.domain.usecase.CameraSettingsUseCase
import com.aipose.camera.posematch.domain.usecase.EngagementNotificationUseCase
import com.aipose.camera.posematch.domain.usecase.CaptureLocationUseCase
import com.aipose.camera.posematch.domain.usecase.CaptureProgressUseCase
import com.aipose.camera.posematch.domain.usecase.ProgressStatsUseCase
import com.aipose.camera.posematch.domain.usecase.AchievementsUseCase
import com.aipose.camera.posematch.domain.usecase.FavoritePoseUseCase
import com.aipose.camera.posematch.domain.usecase.CaptureUseCase
import com.aipose.camera.posematch.domain.usecase.LanguageUseCase
import com.aipose.camera.posematch.domain.usecase.PhotoEditUseCase
import com.aipose.camera.posematch.domain.usecase.PoseLibraryUseCase
import com.aipose.camera.posematch.domain.usecase.PoseLockUseCase
import com.aipose.camera.posematch.domain.usecase.PoseMatchUseCase
import com.aipose.camera.posematch.domain.usecase.PremiumSubscriptionUseCase
import com.aipose.camera.posematch.domain.usecase.RateUsUseCase
import com.aipose.camera.posematch.domain.usecase.SplashStatusUseCase
import com.aipose.camera.posematch.domain.usecase.PoseAnalyticsUseCase
import com.aipose.camera.posematch.domain.usecase.InternetAccessUseCase
import com.aipose.camera.posematch.domain.usecase.TrackEventUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { SplashStatusUseCase(get()) }
    factory { LanguageUseCase(get()) }
    factory { RateUsUseCase(get()) }
    factory { CameraSettingsUseCase(get()) }
    factory { PoseLibraryUseCase(get()) }
    factory { PoseMatchUseCase() }
    factory { PoseLockUseCase(get(), get(), get(), get()) }
    factory { CaptureUseCase(get()) }
    factory { CaptureProgressUseCase() }
    factory { ProgressStatsUseCase(get()) }
    factory { AchievementsUseCase(get()) }
    factory { FavoritePoseUseCase(get()) }
    factory { CaptureLocationUseCase(get()) }
    factory { PhotoEditUseCase(get()) }
    factory { PremiumSubscriptionUseCase(get()) }
    factory { TrackEventUseCase(get()) }
    factory { InternetAccessUseCase(get()) }
    factory { PoseAnalyticsUseCase(get(), get(), get()) }
    factory { EngagementNotificationPicker() }
    factory {
        EngagementNotificationUseCase(
            notificationRepository = get(),
            captureRepository = get(),
            poseRepository = get(),
            splashStatusRepository = get(),
            poseLockUseCase = get(),
            captureProgressUseCase = get(),
            remoteConfigStore = get(),
            picker = get(),
        )
    }
}
