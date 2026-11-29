package com.aipose.camera.posematch.ui.firebaseRemote

import com.aipose.camera.posematch.ads.CameraScreenBottom
import com.aipose.camera.posematch.ads.CaptureAlbumScreenBottom
import com.aipose.camera.posematch.ads.CaptureDetailScreenBottom
import com.aipose.camera.posematch.ads.CollectionsScreenBottom
import com.aipose.camera.posematch.ads.EditorScreenBottom
import com.aipose.camera.posematch.ads.SettingsScreenBottom
import com.aipose.camera.posematch.ads.HomeBottom
import com.aipose.camera.posematch.ads.HomeInlineNative
import com.aipose.camera.posematch.ads.HomeScreenBottom
import com.aipose.camera.posematch.ads.LanguageScreenBottom
import com.aipose.camera.posematch.ads.OnboardScreenBottom
import com.aipose.camera.posematch.ads.OnboardingFullScreenNative
import com.aipose.camera.posematch.ads.PoseAlbumInlineFirst
import com.aipose.camera.posematch.ads.PoseAlbumInlineSecond
import com.aipose.camera.posematch.ads.SuccessScreenBottom
import com.aipose.camera.posematch.data.local.AdsRemoteDataStore
import com.aipose.camera.posematch.ui.firebaseRemote.AppFirebaseRemote.Companion.REMOTE_CONFIG_JSON_KEY
import com.example.ads.AdPlacement
import com.example.ads.AdRemoteStyles
import com.example.ads.AdSlotStyle
import com.example.ads.NativeAdDesign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AdsRemoteConfig(
    @SerialName("splash_interstitial")
    val splashInterstitial: Boolean = false,
    @SerialName("home_screen_bottom_ad")
    val homeScreenBottomAd: BottomAdPosition = BottomAdPosition.Off,
    @SerialName("home_screen_bottom_ad_type")
    val homeScreenBottomAdType: Int = AdRemoteStyles.NATIVE_SMALL,
    @SerialName("language_screen_bottom_ad")
    val languageScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("onboard_screen_bottom_ad")
    val onboardScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("success_screen_bottom_ad")
    val successScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("camera_screen_bottom_ad")
    val cameraScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("editor_screen_bottom_ad")
    val editorScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("collections_screen_bottom_ad")
    val collectionsScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("capture_album_screen_bottom_ad")
    val captureAlbumScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("capture_detail_screen_bottom_ad")
    val captureDetailScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("settings_screen_bottom_ad")
    val settingsScreenBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("pose_album_native_ad")
    val poseAlbumNativeAd: Int = AdRemoteStyles.OFF,
    @SerialName("home_bottom_ad")
    val homeBottomAd: Int = AdRemoteStyles.OFF,
    @SerialName("home_inline_native_ad")
    val homeInlineNativeAd: Int = AdRemoteStyles.OFF,
    @SerialName("home_inline_ad_first_row")
    val homeInlineAdFirstRow: Int = DEFAULT_HOME_INLINE_AD_FIRST_ROW,
    @SerialName("home_inline_ad_every_rows")
    val homeInlineAdEveryRows: Int = DEFAULT_HOME_INLINE_AD_EVERY_ROWS,
    @SerialName("home_inline_ad_max")
    val homeInlineAdMax: Int = DEFAULT_HOME_INLINE_AD_MAX,
    @SerialName("app_open_on_resume")
    val appOpenOnResume: Boolean = false,
    @SerialName("app_open_load_timeout_sec")
    val appOpenLoadTimeoutSeconds: Long = DEFAULT_APP_OPEN_LOAD_TIMEOUT_SECONDS,
    @SerialName("splash_ad_max_wait_sec")
    val splashAdMaxWaitSeconds: Long = DEFAULT_SPLASH_AD_MAX_WAIT_SECONDS,
    @SerialName("inner_interstitial")
    val innerInterstitial: Boolean = false,
    @SerialName("inner_interstitial_click_count")
    val innerInterstitialClickCount: Int = DEFAULT_INNER_INTERSTITIAL_CLICK_COUNT,
    @SerialName("inner_interstitial_splash_fallback")
    val innerInterstitialSplashFallback: Boolean = true,
    @SerialName("photo_save_interstitial")
    val photoSaveInterstitial: Boolean = false,
    @SerialName("inter_load_wait_sec")
    val interLoadWaitSeconds: Long = DEFAULT_INTER_LOAD_WAIT_SECONDS,
    @SerialName("rewarded_load_wait_sec")
    val rewardedLoadWaitSeconds: Long = DEFAULT_REWARDED_LOAD_WAIT_SECONDS,
    @SerialName("rewarded_fallback_wait_sec")
    val rewardedFallbackWaitSeconds: Long = DEFAULT_REWARDED_FALLBACK_WAIT_SECONDS,
    @SerialName("premium_feature_dialog")
    val premiumFeatureDialog: PremiumFeatureDialogMode = PremiumFeatureDialogMode.Off,
    @SerialName("locked_pose_indexes")
    val lockedPoseIndexes: Map<String, List<Int>> = emptyMap(),
    @SerialName("premium_close_delay_sec")
    val premiumCloseDelaySeconds: Long = DEFAULT_PREMIUM_CLOSE_DELAY_SECONDS,
    @SerialName("premium_close_position")
    val premiumClosePosition: PremiumCloseButtonPosition = PremiumCloseButtonPosition.Right,
    @SerialName("show_onboarding_screen")
    val showOnboardingScreen: Boolean = true,
    @SerialName("language_screen")
    val languageScreen: LanguageScreenMode = LanguageScreenMode.Off,
    @SerialName("onboard_inter_ad_key")
    val onboardInterAd: Boolean = false,
    @SerialName("first_session_premium")
    val firstSessionPremium: FirstSessionPremium = FirstSessionPremium.Off,
    @SerialName("returning_session_premium")
    val returningSessionPremium: ReturningSessionPremium = ReturningSessionPremium.Off,
    @SerialName("local_notifications_enabled")
    val localNotifications: Boolean = true,
    @SerialName("onboarding_full_native_ad")
    val onboardingNativeAd: OnboardingNativeAdPosition = OnboardingNativeAdPosition.Off,
    @SerialName("onboarding_full_native_close_delay_sec")
    val onboardingNativeCloseDelaySeconds: Long = DEFAULT_ONBOARDING_NATIVE_CLOSE_DELAY_SECONDS,
    @SerialName("ad_units")
    val adUnits: AdUnitIds = AdUnitIds(),
    @SerialName("native_ad_colors")
    val nativeAdColors: NativeAdColorHexes = NativeAdColorHexes(),
    @SerialName("app_update")
    val appUpdate: AppUpdateRemoteConfig = AppUpdateRemoteConfig(),
) {
    fun slotStyleFor(placement: AdPlacement): AdSlotStyle = when (placement) {
        AdPlacement.HomeScreenBottom ->
            if (homeScreenBottomAd == BottomAdPosition.Off) {
                AdSlotStyle.Hidden
            } else {
                AdRemoteStyles.bannerOrNative(homeScreenBottomAdType)
            }
        AdPlacement.LanguageScreenBottom ->
            AdRemoteStyles.bannerOrNative(languageScreenBottomAd)

        AdPlacement.OnboardScreenBottom ->
            AdRemoteStyles.bannerOrNative(onboardScreenBottomAd)

        AdPlacement.SuccessScreenBottom ->
            AdRemoteStyles.bannerOrNative(successScreenBottomAd)

        AdPlacement.CameraScreenBottom ->
            AdRemoteStyles.bannerOrNative(cameraScreenBottomAd)

        AdPlacement.EditorScreenBottom ->
            AdRemoteStyles.bannerOrNative(editorScreenBottomAd)

        AdPlacement.HomeBottom ->
            AdRemoteStyles.bannerOrNative(homeBottomAd)

        AdPlacement.CollectionsScreenBottom ->
            AdRemoteStyles.bannerOrNative(collectionsScreenBottomAd)

        AdPlacement.CaptureAlbumScreenBottom ->
            AdRemoteStyles.bannerOrNative(captureAlbumScreenBottomAd)

        AdPlacement.CaptureDetailScreenBottom ->
            AdRemoteStyles.bannerOrNative(captureDetailScreenBottomAd)

        AdPlacement.SettingsScreenBottom ->
            AdRemoteStyles.bannerOrNative(settingsScreenBottomAd)

        AdPlacement.PoseAlbumInlineFirst,
        AdPlacement.PoseAlbumInlineSecond,
        -> AdRemoteStyles.bannerOrNative(poseAlbumNativeAd)

        AdPlacement.HomeInlineNative -> AdRemoteStyles.bannerOrNative(homeInlineNativeAd)

        AdPlacement.OnboardingFullScreenNative ->
            if (onboardingNativeAd == OnboardingNativeAdPosition.Off) {
                AdSlotStyle.Hidden
            } else {
                AdSlotStyle.Native(NativeAdDesign.FULL_SCREEN)
            }

        else -> AdSlotStyle.Hidden
    }

    val innerInterstitialClicksPerAd: Int
        get() = innerInterstitialClickCount.coerceIn(MIN_INNER_INTERSTITIAL_CLICK_COUNT, MAX_INNER_INTERSTITIAL_CLICK_COUNT)

    val homeInlineAdRules: HomeInlineAdRules
        get() = HomeInlineAdRules(
            style = AdRemoteStyles.bannerOrNative(homeInlineNativeAd),
            firstAdAfterRows = homeInlineAdFirstRow.coerceIn(MIN_HOME_INLINE_AD_ROWS, MAX_HOME_INLINE_AD_ROWS),
            adEveryRows = homeInlineAdEveryRows.coerceIn(MIN_HOME_INLINE_AD_ROWS, MAX_HOME_INLINE_AD_ROWS),
            maxAds = homeInlineAdMax.coerceIn(0, MAX_HOME_INLINE_ADS),
        )

    val premiumCloseDelay: Int
        get() = premiumCloseDelaySeconds.coerceIn(0L, MAX_PREMIUM_CLOSE_DELAY_SECONDS).toInt()

    val lockedPoseIndexesByCategory: Map<String, Set<Int>>
        get() = lockedPoseIndexes.mapValues { (_, indexes) -> indexes.toSet() }

    val onboardingNativeCloseDelay: Int
        get() = onboardingNativeCloseDelaySeconds
            .coerceIn(0L, MAX_ONBOARDING_NATIVE_CLOSE_DELAY_SECONDS)
            .toInt()

    val appOpenLoadTimeoutMs: Long
        get() = appOpenLoadTimeoutSeconds
            .coerceIn(MIN_AD_WAIT_SECONDS, MAX_APP_OPEN_LOAD_TIMEOUT_SECONDS) * MILLIS_PER_SECOND

    val interLoadWaitMs: Long
        get() = interLoadWaitSeconds
            .coerceIn(MIN_AD_WAIT_SECONDS, MAX_INTER_LOAD_WAIT_SECONDS) * MILLIS_PER_SECOND

    val splashAdMaxWaitMs: Long
        get() = splashAdMaxWaitSeconds
            .coerceIn(MIN_AD_WAIT_SECONDS, MAX_SPLASH_AD_WAIT_SECONDS) * MILLIS_PER_SECOND

    val rewardedLoadWaitMs: Long
        get() = rewardedLoadWaitSeconds
            .coerceIn(MIN_AD_WAIT_SECONDS, MAX_REWARDED_LOAD_WAIT_SECONDS) * MILLIS_PER_SECOND

    val rewardedFallbackWaitMs: Long
        get() = rewardedFallbackWaitSeconds
            .coerceIn(MIN_AD_WAIT_SECONDS, MAX_REWARDED_FALLBACK_WAIT_SECONDS) * MILLIS_PER_SECOND

    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        const val DEFAULT_INNER_INTERSTITIAL_CLICK_COUNT = 3
        private const val MIN_INNER_INTERSTITIAL_CLICK_COUNT = 1
        private const val MAX_INNER_INTERSTITIAL_CLICK_COUNT = 50
        const val DEFAULT_PREMIUM_CLOSE_DELAY_SECONDS = 0L
        const val DEFAULT_APP_OPEN_LOAD_TIMEOUT_SECONDS = 8L
        const val DEFAULT_SPLASH_AD_MAX_WAIT_SECONDS = 12L
        const val DEFAULT_INTER_LOAD_WAIT_SECONDS = 5L
        const val DEFAULT_REWARDED_LOAD_WAIT_SECONDS = 10L
        const val DEFAULT_REWARDED_FALLBACK_WAIT_SECONDS = 6L
        const val DEFAULT_ONBOARDING_NATIVE_CLOSE_DELAY_SECONDS = 0L
        private const val MAX_PREMIUM_CLOSE_DELAY_SECONDS = 30L
        private const val MAX_ONBOARDING_NATIVE_CLOSE_DELAY_SECONDS = 30L
        const val DEFAULT_HOME_INLINE_AD_FIRST_ROW = 1
        const val DEFAULT_HOME_INLINE_AD_EVERY_ROWS = 3
        const val DEFAULT_HOME_INLINE_AD_MAX = 2
        private const val MIN_HOME_INLINE_AD_ROWS = 1
        private const val MAX_HOME_INLINE_AD_ROWS = 50
        private const val MAX_HOME_INLINE_ADS = 10
        private const val MIN_AD_WAIT_SECONDS = 1L
        private const val MAX_APP_OPEN_LOAD_TIMEOUT_SECONDS = 20L
        private const val MAX_SPLASH_AD_WAIT_SECONDS = 30L
        private const val MAX_INTER_LOAD_WAIT_SECONDS = 15L
        private const val MAX_REWARDED_LOAD_WAIT_SECONDS = 20L
        private const val MAX_REWARDED_FALLBACK_WAIT_SECONDS = 15L
        private const val MILLIS_PER_SECOND = 1000L

        private val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
            encodeDefaults = true
        }

        fun fromJsonOrNull(raw: String): AdsRemoteConfig? =
            runCatching { json.decodeFromString(serializer(), raw) }.getOrNull()
    }
}

class AdsRemoteConfigStore(
    private val dataStore: AdsRemoteDataStore,
) {

    private val _config = MutableStateFlow(AdsRemoteConfig())

    val config: StateFlow<AdsRemoteConfig> = _config.asStateFlow()

    val current: AdsRemoteConfig get() = _config.value

    private val stateLock = Mutex()

    private var hasLoadedState = false

    suspend fun restore() {
        stateLock.withLock {
            if (hasLoadedState) return
            val persisted = dataStore.getString(REMOTE_CONFIG_JSON_KEY, "")
            AdsRemoteConfig.fromJsonOrNull(persisted)?.let { _config.value = it }
            hasLoadedState = true
        }
    }

    suspend fun update(config: AdsRemoteConfig) {
        stateLock.withLock {
            _config.value = config
            hasLoadedState = true
        }
        dataStore.putString(REMOTE_CONFIG_JSON_KEY, config.toJson())
    }
}
