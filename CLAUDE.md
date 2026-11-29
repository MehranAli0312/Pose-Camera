---
description: project rule file. Architecture, UI, Figma-to-Compose.
alwaysApply: true
---

#Project Rules

This is the **only** rule file. Write all code inside these rules and the existing repo patterns. Reuse first. Do not invent parallel architecture, navigation, DI, permission, or delete flows.

**Reuse → Extend → Implement.** Never rebuild.

---

## Stack

Kotlin · Jetpack Compose · Material 3 · MVVM + Clean Architecture · **Koin only** · Navigation Compose · Coroutines + Flow · **StateFlow** (not LiveData) · DataStore · Coil · Lottie · Shimmer · ML Kit · Firebase (Analytics, Crashlytics, Remote Config) · Glance · OkHttp if needed · minSdk 24 · compile/target 37 · Java 11


---

## Architecture

```text
UI → ViewModel → UseCase → Repository → DataSource
```

- **UI:** render state, user events, navigation. No Repository, DataSource, MediaStore, file IO, or business logic.
- **ViewModel:** thin. State + UseCases. `viewModelScope`. Never `GlobalScope`.
- **UseCase:** business rules and multi-step work.
- **Repository:** data abstraction. No UI logic.
- **DataSource:** MediaStore, file system, Android APIs.
- Domain layer: no Android APIs (`Context`, `Uri`, `Cursor`, `Bitmap`, MediaStore types).
- State: `private val _uiState = MutableStateFlow(...)` + `val uiState = _uiState.asStateFlow()`.
- Prefer sealed UI states (`Loading` / `Content` / `Empty` / `Error`). No impossible boolean combos.
- Cancel previous scan before starting a new one. No fake delays instead of real work.
- One focused type per file. Do not add unused interfaces or one-impl wrappers.

---

## Screen files (mandatory)

`*Screen.kt` is a thin entry only: collect state, navigate, wire callbacks. Tiny private helpers (&lt; ~15 lines) only if extracting hurts clarity.

**Do not keep in `*Screen.kt`:** enums / sealed types, UI `data class`es, static lists, list / item / shimmer / empty / card composables.

```text
ui/screens/<feature>/
├── <Feature>Screen.kt     # entry + orchestration
├── components/            # list, item, shimmer, empty, bars, dialogs
├── models/                # tabs, filters, presentation models
└── data/                  # static configs only if not domain
```

Shared UI → `ui/common/`. Feature-only → feature `components/` / `models/`. Domain models stay in `domain/models`.

---

**Remote Config values:** all values live in one Firebase JSON parameter, `remote_confiq_json_key` (`AppFirebaseRemote.REMOTE_CONFIG_JSON_KEY`). Never add a separate Firebase key, never read `remoteConfig.getX(...)` outside `AppFirebaseRemote.readRemoteConfig()`, and never add a one-off getter on `AppFirebaseRemote`.
1. Add a field with a default and a snake_case `@SerialName` to the `@Serializable` `AdsRemoteConfig` (or to its nested `AdUnitIds` / `NativeAdColorHexes` / `AppUpdateRemoteConfig`).
2. Multi-value `Long` keys use an enum with `remoteValue` and a nested `Serializer : RemoteValueEnumSerializer`, like `BottomAdPosition`.
3. Add the same key and value to the Firebase JSON. A key missing from the JSON falls back to the data class default, and `res/xml/remote_config_defaults.xml` stays `{}`.
4. Parsing (`AdsRemoteConfig.fromJsonOrNull`) and persistence (`AdsRemoteConfigStore` stores the whole config as one JSON string in DataStore) need no per-key code.
5. Consumers inject `AdsRemoteConfigStore` (Koin) and read `store.current.<field>` (or collect `store.config` when the UI must react to changes).
6. Update `AdsRemoteConfigJsonTest` (its embedded template must match the defaults key for key) and `firebase/remote_confiq_json_key.json` in the same change.

---

## Ads (mandatory)

The ads flow mirrors the Promptora app. `:ads` is a shared library module; keep it in sync with Promptora's `ads` module and change it only for generic fixes, never for app-specific rules.

```text
:ads module (generic)                       app/ads + ui/firebaseRemote (app rules)
├── AdsManager / DefaultAdsManager          ├── AppAdPlacements.kt (every placement id)
├── FullScreenAdController (cache by format)├── AppAdsBindings.kt (Koin, fullscreen styles)
├── AdPool (banner/native reuse)            ├── InnerInterstitialAds (click counter)
├── NativeAdFeed / BannerAdFeed (lists)     ├── MissedSplashAd, CommercialBreakAds
├── AdsSlot / AdsPreparedSlot / AdsFeed*    ├── ScreenAds.unlockWithAd (rewarded)
└── AdsAppLifecycleObserver (app open)      └── AdsRemoteConfig, AdUnitIds, HomeInlineAdRules
```

- Screens never touch SDK objects. They render `AdsSlot` / `AdsPreparedSlot` / feed composables or call a trigger (`rememberInnerInterstitial`, `rememberMissedSplashAd`, `rememberScreenAds`).
- A new placement: add it to `AppAdPlacements.kt`, map its style in `AdsRemoteConfig.slotStyleFor` (banner/native) or `AppAdSlotStyleProvider.fullscreenStyleFor` (full screen), add its Remote Config key, and update the test template and Firebase JSON.
- Pro users get no ads and no requests. Every gate already checks this; do not add a separate check.

### Banner/native style ids (`AdRemoteStyles`)

`0` off · `1` adaptive banner · `2` collapsible bottom banner · `3` rectangle (MREC) · `4` inline banner · `5` small native · `6` medium native · `7` collapsible native · `8` dismissible native.
All `*_screen_bottom_ad`, `home_bottom_ad`, `home_inline_native_ad`, `pose_album_native_ad`, `onboard_screen_bottom_ad` keys use these ids.

### Ad units (`ad_units`)

`splash_inter` (splash and onboarding-end inter), `activity_inter` (inner, photo save, rewarded fallback), `activity_banner`, `activity_native` (all screen, list and Home bottom ads), `onboard_full_native`, `app_open_on_resume`, `rewarded`. Do not add per-screen unit keys; every banner/native placement shares `activity_banner` / `activity_native`.

### Inner interstitial (global click counter)

- Shown only on forward navigation clicks: pose open (`rememberPoseCameraOpener`), Settings/Collections open, capture album/photo open, Settings → Language, Camera → Collections, Photo Success exits.
- **Never on back.** No interstitial on back presses, top-bar back, discard or close actions.
- `inner_interstitial_click_count` (default 3, clamped 1–50): every Nth click shows the ad. The counter is global across screens.
- The counter resets to 0 whenever **any** full-screen ad becomes visible (rewarded, rewarded fallback, app open, splash, photo save, inner). This keeps a user who just watched a rewarded ad from getting an inter on the next click.
- Loading: the inner inter loads only when it is one click away from being due (counter ≥ `inner_interstitial_click_count - 1`): on that click, when a trigger screen is visible, or when a full-screen ad is dismissed (after the full-screen lock is free). Never load right after the counter resets; an ad loaded early and never shown lowers the show rate.
- No inner inter on: paywall/Pro, Splash, Camera → Photo Edit (photo save has its own inter), and Language apply (the app restarts with the new language).

### Launch flow ads

- Splash shows `splash_interstitial` if loaded within `splash_ad_max_wait_sec` (splash lasts at least 5 s).
- Splash ad shown: onboarding-end inter (`onboard_inter_ad_key`, first session) loads on the last onboarding page and shows after onboarding, or at the premium cross when premium follows onboarding.
- Splash ad missed: it is retried at Language **Done**, then at onboarding end, premium exit, or the first Home click. When the missed ad is shown, onboarding-end inter is neither loaded nor shown.
- App open on resume is blocked on Camera/Photo Edit routes and while any paywall is visible (`TrackPaywallVisibility`).

### Rewarded unlock

`ScreenAds.unlockWithAd(PremiumRewarded, RewardedFallbackInterstitial)`: rewarded first (`rewarded_load_wait_sec`), interstitial fallback (`rewarded_fallback_wait_sec`). The lock sheet closes as soon as the ad covers the screen (`onAdShown`); the unlock still completes after the ad.

### Lists and banners

- Lists must hold ads per slot at the list level: native → `rememberNativeAdFeed` + `AdsFeedNative`, banner → `rememberBannerAdFeed` + `AdsFeedBanner`. Never put `AdsSlot` per item in a lazy list; it destroys and re-requests the ad on every scroll.
- Feed slots refresh only after 60 s of display when they become visible again.
- Home list positions: `home_inline_ad_first_row` (default 1), `home_inline_ad_every_rows` (default 3), `home_inline_ad_max` (default 2), built by `HomeInlineAdRules.adPositions`. Ads take the same padding as pose cards so the gaps match.
- `BannerAdView` hosts the SDK view inside its own `FrameLayout` and only clears that container on release. Do not go back to returning `ad.getView()` directly from `AndroidView`: in lazy lists the old item then removes the banner from the new item and the slot shows empty.
- Hide bottom ads when the screen has no content (Collections shows its bottom ad only when the open tab has items).

### Locked poses

`premium_feature_dialog` (1 = on) enables locks for free users. `locked_pose_indexes` maps category → 0-based indexes (poses sorted by id inside the category). A listed category locks only those indexes, `[]` unlocks the whole category, and a missing category falls back to `LockedPoseCatalog` defaults.

### Analytics

- Ad events: `ad_requested`, `ad_show_called`, `ad_show_skipped`, `ad_loaded`, `ad_failed`, `ad_shown`, `ad_impression`, `ad_clicked`, `ad_dismissed`, `ad_reward_earned`, with params `ad_format`, `ad_placement`, `ad_detail`, `user_flow`.
- Pose events: `pose_click`, `pose_camera_open`, `pose_unlock_success`, with params `pose_id`, `pose_name`, `pose_category`, `pose_index`, `pose_category_index` (e.g. `Viral_3`), `pose_locked`, `pose_source`, `user_flow`.

### Pose images (asset pack)

The first image of each category (`*_1.webp`) stays in `app/src/main/assets/poses`; all others live in the `:pose_images` fast-follow asset pack. Debug merges the pack folder into app assets; release resolves pack images through `PoseImageAssetDataSource` and hides those poses until the pack is installed. New pose images go into `pose_images/src/main/assets/poses`, except a new category's first image.

### Pose detection (on-demand module)

- ML Kit pose detection (native lib, models and `MlKitPoseLandmarkEngine`) lives only in the `:pose_detection` dynamic feature module (on-demand). The base app must never depend on ML Kit; it talks to it through `data/pose/PoseLandmarkEngine`.
- `poseengine/PoseDetectionModule` owns install state, prefetch, install, the Play confirmation dialog and engine loading (SplitCompat + reflection on `MlKitPoseLandmarkEngine`, kept by the R8 rule in `app/proguard-rules.pro`). `MlKitInitProvider` is removed in the module manifest, so the engine calls `MlKit.initialize` itself.
- Prefetch starts on Home (`rememberPoseDetection().prefetch()`): immediate install on unmetered networks, `deferredInstall` on mobile data. The camera auto-starts the download once per visit and shows `PoseDetectionBanner` (download, progress, installing, offline, retry). Photo capture keeps working; matching starts by itself when the state turns `Ready`.
- `MyApp` and `MainActivity` must keep `SplitCompat.install` / `SplitCompat.installActivity` in `attachBaseContext`.
- Base code that needs a library ML Kit used to bring in transitively must declare it directly (for example `androidx.exifinterface`).
- On-demand download only works for installs from Play (internal testing). Sideloaded or `gradlew installDebug` builds report `APP_NOT_OWNED` and show the retry banner; deploy from Android Studio with the `pose_detection` module checked, or `adb install-multiple` base + feature APKs, to test with the module present.

### Testing ads on a device

- Debug uses Google test unit ids; the live Remote Config still drives on/off and counts.
- A returning session can open the start paywall right after the splash ad. Close the paywall before testing Home.
- The AdMob native validator popup can cover the bottom of the screen and swallow swipes.
- Check behaviour with `adb logcat -s Ads:D` (requests, loads, skips) rather than guessing from screenshots.

---

## Comments (mandatory)

**This project is comment-free. Never add a comment to any file.**

- No `//`, no `/* */`, no KDoc `/** */`, no XML `<!-- -->`, no TODO / FIXME / region markers, no commented-out code.
- This applies to every file you create or edit: Kotlin, Gradle KTS, XML, manifest, resources, JSON.
- Never re-add comments that were removed, and never explain code in a trailing comment.
- Make the code self-explanatory instead: clear names, small focused functions, extracted composables, sealed states, named constants instead of magic values.
- If something truly cannot be understood without prose, that is a signal to rename or split it, not to comment it.
- Only exception: strings that merely look like comments (URLs such as `"https://..."`, `content://`, `market://`) stay as they are.

---

## UI and resources

- Reuse theme colors, typography, and existing components () before creating new ones.
- No hardcoded user-facing strings or URLs. Use `strings.xml` / plurals / content descriptions.
- Match existing coding style. Smallest safe change. Do not rewrite unrelated files.
- Register new VM / UseCase / Repo / DataSource in existing Koin modules only.

---

## Figma → Compose (MCP)

When the user pastes a Figma URL or asks to match a Figma frame, this section is mandatory.

Parse `https://www.figma.com/design/:fileKey/...?node-id=30-4778` → `fileKey` + `nodeId` `30:4778` (hyphen → colon). Do not guess a node id.

### Always

1. Inspect the **existing** screen, ViewModel, nav, state, and reusable components **before** any UI change.
2. Pull design via Figma MCP: `get_design_context` first (primary). Use screenshot only to orient or verify. Download real icons/images via MCP assets.
3. Treat MCP output as a **reference**. Adapt it to this repo: Compose + Material 3 + existing theme/components. Never paste React/Tailwind.
4. If the named screen already exists: **update/refactor it**. Do not create a duplicate screen.
5. Preserve behavior, ViewModel, and navigation unless the design is UI-only.
6. Use **actual Figma assets** when MCP provides them. No placeholder icons, drawn SVGs, or “close enough” images.
7. Match spacing, padding, size, type, color, corner radius, alignment, and layout as closely as possible.
8. Map Figma colors/type to existing theme tokens when they match. Add a resource only when the design introduces a new token the theme does not have.
9. After coding, compare the result to the Figma frame and these rules; fix mismatches.


# RTL / Arabic support (all Android Compose projects)

Every app must work in Arabic (RTL). Android mirrors the layout in RTL; that is correct.
Never force the whole app to LTR (`android:supportsRtl="false"` or a root
`LayoutDirection.Ltr`). Write all new UI code so it already works in RTL:

- **Direction-neutral layout:** use `start`/`end`, never `left`/`right`, in padding,
  alignment and arrangement. No hard-coded x offsets that assume LTR.
- **Directional icons:** every new vector icon that shows direction (back, forward, next,
  list chevron, prev/next) gets `android:autoMirrored="true"`, after `xmlns:android`.
  Don't mirror media controls, up/down arrows, checkmarks, logos, flags or illustrations.
  If you rotate a mirrored icon by ±90°, flip the angle in RTL
  (`LocalLayoutDirection.current == LayoutDirection.Rtl`).
- **Number + unit:** a number next to a Latin unit ("1.5 MB", "32.5 °C", "4432 mV")
  swaps order in RTL. Build these values only through the project's central formatter,
  and wrap them in a first-strong isolate (U+2068 … U+2069). If the project has no helper
  yet, add one once in `util/BidiText.kt`:
  `fun String.bidiIsolate(): String = "\u2068$this\u2069"`.
  Use U+2068, not U+2066 (U+2066 reverses translated Arabic words). If a number and a
  unit are two `Text`s in a `Row`, wrap that `Row` in `LtrLayout { }`.
- **Charts and Canvas:** a Canvas always draws left-to-right, but the Texts around it
  mirror. Wrap every chart that has axis or slot labels in `LtrLayout { }` (add
  `ui/common/LtrLayout.kt` once if missing:
  `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)`).
  Any other custom drawing must read `LocalLayoutDirection`.
- **Digits:** the app locale is set with Latin digits (`nu=latn`) for languages whose
  default digits aren't 0–9 (`LanguageViewModel.applyLanguage`). Don't bypass it: format
  numbers with the default locale, or with `Locale.US` only where a fixed format is
  required. Never hard-code Arabic-Indic digits.
- **Strings:** every user-visible text goes in `strings.xml` with placeholders
  (`%1$s MB`) so translators control word order. Never build sentences by joining
  strings in code.
- **Don't** set `TextDirection.Content` globally in the typography, and don't
  force-LTR whole screens to hide an RTL bug; fix the specific component.

When a change touches UI, say in the reply whether it was checked in Arabic (RTL). When
testing on a device in RTL, tap by text via `uiautomator dump` bounds, not by fixed
coordinates.