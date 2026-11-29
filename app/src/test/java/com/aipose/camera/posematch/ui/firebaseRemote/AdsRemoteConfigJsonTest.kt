package com.aipose.camera.posematch.ui.firebaseRemote

import com.aipose.camera.posematch.ads.HomeInlineNative
import com.aipose.camera.posematch.ads.HomeScreenBottom
import com.aipose.camera.posematch.ads.LanguageScreenBottom
import com.aipose.camera.posematch.ads.OnboardScreenBottom
import com.aipose.camera.posematch.ads.PoseAlbumInlineSecond
import com.aipose.camera.posematch.ads.SuccessScreenBottom
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdRemoteStyles
import com.example.ads.AdSlotStyle
import com.example.ads.BannerStyle
import com.example.ads.NativeAdDesign
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdsRemoteConfigJsonTest {

    @Test
    fun firebaseTemplateMatchesDefaultsKeyForKey() {
        assertEquals(
            Json.parseToJsonElement(FIREBASE_TEMPLATE),
            Json.parseToJsonElement(AdsRemoteConfig().toJson()),
        )
        assertEquals(AdsRemoteConfig(), AdsRemoteConfig.fromJsonOrNull(FIREBASE_TEMPLATE))
    }

    @Test
    fun missingKeysFallBackToDefaults() {
        val config = AdsRemoteConfig.fromJsonOrNull(
            """{"splash_interstitial": true, "ad_units": {"rewarded": " ca-app-pub-1/2 "}}""",
        )

        assertEquals(
            AdsRemoteConfig(
                splashInterstitial = true,
                adUnits = AdUnitIds(rewarded = " ca-app-pub-1/2 "),
            ),
            config,
        )
    }

    @Test
    fun numericCodesMapToEnums() {
        val config = AdsRemoteConfig.fromJsonOrNull(
            """
            {
              "home_screen_bottom_ad": 2,
              "onboarding_full_native_ad": 1,
              "premium_feature_dialog": 1,
              "premium_close_position": 1,
              "first_session_premium": 3,
              "returning_session_premium": 1,
              "language_screen": 2,
              "app_update": {"version_code": 42, "force_update": true}
            }
            """,
        )

        assertEquals(BottomAdPosition.AboveBottomBar, config?.homeScreenBottomAd)
        assertEquals(OnboardingNativeAdPosition.AfterFirstStep, config?.onboardingNativeAd)
        assertEquals(PremiumFeatureDialogMode.On, config?.premiumFeatureDialog)
        assertEquals(PremiumCloseButtonPosition.Left, config?.premiumClosePosition)
        assertEquals(FirstSessionPremium.AfterOnboarding, config?.firstSessionPremium)
        assertEquals(ReturningSessionPremium.AfterSplash, config?.returningSessionPremium)
        assertEquals(LanguageScreenMode.SecondSession, config?.languageScreen)
        assertEquals(AppUpdateRemoteConfig(versionCode = 42L, forceUpdate = true), config?.appUpdate)
    }

    @Test
    fun everySlotUsesTheBannerOrNativeScale() {
        val config = AdsRemoteConfig(
            homeScreenBottomAd = BottomAdPosition.BelowBottomBar,
            homeScreenBottomAdType = AdRemoteStyles.COLLAPSIBLE_BOTTOM_BANNER,
            languageScreenBottomAd = AdRemoteStyles.MEDIUM_RECTANGLE,
            onboardScreenBottomAd = AdRemoteStyles.ADAPTIVE_BANNER,
            successScreenBottomAd = AdRemoteStyles.NATIVE_MEDIUM,
            poseAlbumNativeAd = AdRemoteStyles.MEDIUM_RECTANGLE,
            homeInlineNativeAd = AdRemoteStyles.NATIVE_SMALL,
        )

        assertEquals(
            AdSlotStyle.Banner(BannerStyle.COLLAPSIBLE_BOTTOM),
            config.slotStyleFor(AdPlacement.HomeScreenBottom),
        )
        assertEquals(
            AdSlotStyle.Banner(BannerStyle.MEDIUM_RECTANGLE),
            config.slotStyleFor(AdPlacement.LanguageScreenBottom),
        )
        assertEquals(
            AdSlotStyle.Banner(BannerStyle.ADAPTIVE),
            config.slotStyleFor(AdPlacement.OnboardScreenBottom),
        )
        assertEquals(
            AdSlotStyle.Native(NativeAdDesign.MEDIUM),
            config.slotStyleFor(AdPlacement.SuccessScreenBottom),
        )
        assertEquals(
            AdSlotStyle.Banner(BannerStyle.MEDIUM_RECTANGLE),
            config.slotStyleFor(AdPlacement.PoseAlbumInlineSecond),
        )
        assertEquals(
            AdSlotStyle.Native(NativeAdDesign.SMALL),
            config.slotStyleFor(AdPlacement.HomeInlineNative),
        )
    }

    @Test
    fun homeBottomAdStaysHiddenWhileItsPositionIsOff() {
        val config = AdsRemoteConfig(homeScreenBottomAdType = AdRemoteStyles.NATIVE_SMALL)

        assertEquals(AdSlotStyle.Hidden, config.slotStyleFor(AdPlacement.HomeScreenBottom))
    }

    @Test
    fun unknownEnumCodeFallsBackAndUnknownKeysAreIgnored() {
        val config = AdsRemoteConfig.fromJsonOrNull(
            """{"home_screen_bottom_ad": 9, "premium_close_position": 7, "first_session_premium": 4, "future_flag": true}""",
        )

        assertEquals(AdsRemoteConfig(), config)
    }

    @Test
    fun quotedValuesAreAcceptedAndNullUsesDefault() {
        val config = AdsRemoteConfig.fromJsonOrNull(
            """{"inner_interstitial": "true", "inner_interstitial_click_count": "4", "splash_ad_max_wait_sec": null}""",
        )

        assertEquals(
            AdsRemoteConfig(innerInterstitial = true, innerInterstitialClickCount = 4),
            config,
        )
    }

    @Test
    fun brokenJsonIsRejected() {
        assertNull(AdsRemoteConfig.fromJsonOrNull(""))
        assertNull(AdsRemoteConfig.fromJsonOrNull("{\"splash_interstitial\": tru"))
        assertNull(AdsRemoteConfig.fromJsonOrNull("{\"splash_interstitial\": \"maybe\"}"))
    }

    @Test
    fun adUnitsAreTrimmedWhenResolved() {
        val units = AdUnitIds(rewarded = " ca-app-pub-1/2 ")

        assertEquals(
            "ca-app-pub-1/2",
            units.unitFor(AdFormat.REWARDED, AdPlacement("x")),
        )
    }

    private companion object {
        const val FIREBASE_TEMPLATE = """
        {
          "show_onboarding_screen": true,
          "onboard_inter_ad_key": false,
          "first_session_premium": 0,
          "returning_session_premium": 0,
          "language_screen": 0,
          "local_notifications_enabled": true,
          "splash_interstitial": false,
          "splash_ad_max_wait_sec": 12,
          "app_open_on_resume": false,
          "app_open_load_timeout_sec": 8,
          "inner_interstitial": false,
          "inner_interstitial_click_count": 3,
          "inner_interstitial_splash_fallback": true,
          "photo_save_interstitial": false,
          "inter_load_wait_sec": 5,
          "rewarded_load_wait_sec": 10,
          "rewarded_fallback_wait_sec": 6,
          "home_screen_bottom_ad": 0,
          "home_screen_bottom_ad_type": 5,
          "language_screen_bottom_ad": 0,
          "onboard_screen_bottom_ad": 0,
          "success_screen_bottom_ad": 0,
          "camera_screen_bottom_ad": 0,
          "editor_screen_bottom_ad": 0,
          "collections_screen_bottom_ad": 0,
          "capture_album_screen_bottom_ad": 0,
          "capture_detail_screen_bottom_ad": 0,
          "settings_screen_bottom_ad": 0,
          "pose_album_native_ad": 0,
          "home_bottom_ad": 0,
          "home_inline_native_ad": 0,
          "home_inline_ad_first_row": 1,
          "home_inline_ad_every_rows": 3,
          "home_inline_ad_max": 2,
          "onboarding_full_native_ad": 0,
          "onboarding_full_native_close_delay_sec": 0,
          "premium_feature_dialog": 0,
          "locked_pose_indexes": {},
          "premium_close_delay_sec": 0,
          "premium_close_position": 0,
          "ad_units": {
            "splash_inter": "",
            "activity_inter": "",
            "activity_banner": "",
            "activity_native": "",
            "onboard_full_native": "",
            "app_open_on_resume": "",
            "rewarded": ""
          },
          "native_ad_colors": {
            "cta_bg": "#FFFFFF",
            "cta_text": "#077EFC",
            "label_bg": "#077EFC",
            "label_text": "#FFFFFF"
          },
          "app_update": {
            "version_code": 0,
            "force_update": false
          }
        }
        """
    }
}
