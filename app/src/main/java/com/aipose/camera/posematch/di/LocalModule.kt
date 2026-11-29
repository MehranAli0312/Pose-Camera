package com.aipose.camera.posematch.di

import androidx.room.Room
import com.aipose.camera.posematch.data.analytics.AnalyticsDataSource
import com.aipose.camera.posematch.data.local.AdsRemoteDataStore
import com.aipose.camera.posematch.data.local.AppDataStore
import com.aipose.camera.posematch.data.local.AppDatabase
import com.aipose.camera.posematch.data.local.CaptureDraftStore
import com.aipose.camera.posematch.data.local.CaptureFileDataSource
import com.aipose.camera.posematch.data.local.CaptureGalleryDataSource
import com.aipose.camera.posematch.data.local.DeviceLocationDataSource
import com.aipose.camera.posematch.data.local.ImportedPoseFileDataSource
import com.aipose.camera.posematch.data.local.NetworkConnectivityChecker
import com.aipose.camera.posematch.data.local.PoseAssetDataSource
import com.aipose.camera.posematch.data.local.PoseImageAssetDataSource
import com.aipose.camera.posematch.data.local.PoseImageDataSource
import com.aipose.camera.posematch.data.local.PoseShareDataSource
import com.aipose.camera.posematch.data.notification.EngagementNotificationDataSource
import com.aipose.camera.posematch.data.notification.EngagementWorkScheduler
import com.aipose.camera.posematch.data.notification.NotificationLaunchStore
import com.aipose.camera.posematch.data.notification.PushNotificationDataSource
import com.aipose.camera.posematch.data.pose.CaptureProcessor
import com.aipose.camera.posematch.poseengine.PoseDetectionModule
import com.aipose.camera.posematch.data.pose.PhotoGradingEngine
import com.aipose.camera.posematch.domain.models.ProPlan
import com.aipose.camera.posematch.ui.common.PremiumPurchaseLauncher
import com.pdfutility.billing.BillingManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val localModule = module {
    single { AdsRemoteDataStore(androidContext()) }
    single {
        BillingManager(androidContext())
            .setSubscriptions(ProPlan.subscriptionProductIds)
            .setNonConsumables(ProPlan.oneTimeProductIds)
    }
    single { PremiumPurchaseLauncher(get()) }
    single { AppDataStore(get()) }
    single { NetworkConnectivityChecker(androidContext()) }
    single { AnalyticsDataSource() }

    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, AppDatabase.NAME).build()
    }
    single { get<AppDatabase>().captureDao() }
    single { get<AppDatabase>().customPoseDao() }

    single { PoseAssetDataSource(androidContext()) }
    single { PoseImageAssetDataSource(androidContext()) }
    single { ImportedPoseFileDataSource(androidContext()) }
    single { PoseImageDataSource(androidContext()) }
    single { PoseShareDataSource(androidContext()) }
    single { CaptureGalleryDataSource(androidContext()) }
    single { CaptureFileDataSource(androidContext()) }
    single { CaptureDraftStore() }
    single { DeviceLocationDataSource(androidContext()) }
    single { EngagementNotificationDataSource(androidContext(), get()) }
    single { EngagementWorkScheduler(androidContext()) }
    single { NotificationLaunchStore() }
    single { PushNotificationDataSource(androidContext()) }
    single { PoseDetectionModule(androidContext()) }
    single { PhotoGradingEngine() }
    single { CaptureProcessor(get()) }
}
