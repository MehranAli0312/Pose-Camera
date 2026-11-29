package com.aipose.camera.posematch.domain.models

enum class AdAnalyticsAction(val eventName: String) {
    Requested("ad_requested"),
    ShowCalled("ad_show_called"),
    ShowSkipped("ad_show_skipped"),
    RewardEarned("ad_reward_earned"),
    Loaded("ad_loaded"),
    Failed("ad_failed"),
    Shown("ad_shown"),
    Impression("ad_impression"),
    Clicked("ad_clicked"),
    Dismissed("ad_dismissed"),
}
