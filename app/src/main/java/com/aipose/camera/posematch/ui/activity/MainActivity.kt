package com.aipose.camera.posematch.ui.activity

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import com.example.ads.AdsManager
import com.example.ads.lifecycle.AdsAppLifecycleObserver
import com.example.common.Constants
import com.example.common.update.InAppUpdateManager
import com.aipose.camera.posematch.data.local.NetworkConnectivityChecker
import com.aipose.camera.posematch.data.notification.NotificationLaunchStore
import com.aipose.camera.posematch.data.notification.clearNotificationTarget
import com.aipose.camera.posematch.data.notification.notificationTarget
import com.aipose.camera.posematch.ads.loadSplashAdOnSdkReady
import com.aipose.camera.posematch.domain.usecase.EngagementNotificationUseCase
import com.aipose.camera.posematch.ui.common.AppSystemBars
import com.aipose.camera.posematch.ui.common.LocalAppSystemBars
import com.aipose.camera.posematch.ui.firebaseRemote.AppFirebaseRemote
import com.aipose.camera.posematch.ui.firebaseRemote.AdsRemoteConfigStore
import com.aipose.camera.posematch.ui.screens.MainScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import com.google.android.play.core.splitcompat.SplitCompat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val systemBars by lazy { AppSystemBars(window) }
    private val adsManager: AdsManager by inject()
    private val adsLifecycleObserver: AdsAppLifecycleObserver by inject()
    private val appFirebaseRemote: AppFirebaseRemote by inject()
    private val adsRemoteConfigStore: AdsRemoteConfigStore by inject()
    private val networkConnectivityChecker: NetworkConnectivityChecker by inject()
    private val notificationLaunchStore: NotificationLaunchStore by inject()
    private val engagementNotificationUseCase: EngagementNotificationUseCase by inject()
    private val inAppUpdateManager = InAppUpdateManager(this)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        SplitCompat.installActivity(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            Constants.splashEnd = false
            handleNotificationLaunch(intent)
        }
        enableEdgeToEdge()
        systemBars.applyImmersiveBehavior()
        startAdsForFirstActivity(savedInstanceState == null)
        observeAppUpdateConfig()

        goToNext()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationLaunch(intent)
    }

    private fun handleNotificationLaunch(intent: Intent) {
        val target = intent.notificationTarget() ?: return
        intent.clearNotificationTarget()
        notificationLaunchStore.put(target)
        lifecycleScope.launch {
            runCatching { engagementNotificationUseCase.onNotificationOpened() }
        }
    }

    private fun observeAppUpdateConfig() {
        lifecycleScope.launch {
            Constants.splashEnded.first { ended -> ended }
            appFirebaseRemote.appUpdateConfig
                .filter { config -> config.versionCode > 0 }
                .distinctUntilChanged()
                .collect { config ->
                    withResumed {
                        inAppUpdateManager.checkForUpdate(
                            requiredVersionCode = config.versionCode,
                            forceUpdate = config.forceUpdate,
                        )
                    }
                }
        }
    }

    private fun startAdsForFirstActivity(isFreshStart: Boolean) {
        lifecycleScope.launch {
            runCatching { adsManager.requestConsent(this@MainActivity) }
        }

        if (isFreshStart) {
            loadSplashAdOnSdkReady(
                adsManager = adsManager,
                remoteConfigStore = adsRemoteConfigStore,
                scope = lifecycleScope,
            )
        }

        lifecycleScope.launch {
            runCatching {
                networkConnectivityChecker.observeActiveInternet()
                    .drop(1)
                    .filter { isOnline -> isOnline }
                    .collect { appFirebaseRemote.refreshIfFetchFailed() }
            }
        }
    }

    @Deprecated("Routed through the Activity Result API")
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        adsLifecycleObserver.onExternalScreenLaunched()
        super.startActivityForResult(intent, requestCode, options)
    }

    @Deprecated("Routed through the Activity Result API")
    override fun startIntentSenderForResult(
        intent: IntentSender,
        requestCode: Int,
        fillInIntent: Intent?,
        flagsMask: Int,
        flagsValues: Int,
        extraFlags: Int,
        options: Bundle?,
    ) {
        adsLifecycleObserver.onExternalScreenLaunched()
        super.startIntentSenderForResult(
            intent,
            requestCode,
            fillInIntent,
            flagsMask,
            flagsValues,
            extraFlags,
            options,
        )
    }

    override fun startActivities(intents: Array<out Intent>?, options: Bundle?) {
        adsLifecycleObserver.onExternalScreenLaunched()
        super.startActivities(intents, options)
    }

    private fun goToNext() {
        setContent {
            CompositionLocalProvider(LocalAppSystemBars provides systemBars) {
                MainScreen()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) systemBars.applyImmersiveBehavior()
    }
}
