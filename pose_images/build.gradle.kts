plugins {
    alias(libs.plugins.android.asset.pack)
}

assetPack {
    packName = "pose_images"
    dynamicDelivery {
        deliveryType = "fast-follow"
    }
}
