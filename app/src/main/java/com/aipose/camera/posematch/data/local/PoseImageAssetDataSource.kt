package com.aipose.camera.posematch.data.local

import android.content.Context
import android.util.Log
import com.google.android.play.core.assetpacks.AssetPackManager
import com.google.android.play.core.assetpacks.AssetPackManagerFactory
import com.google.android.play.core.assetpacks.AssetPackState
import com.google.android.play.core.assetpacks.AssetPackStateUpdateListener
import com.google.android.play.core.assetpacks.model.AssetPackStatus
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PoseImageAssetDataSource(context: Context) {

    private val assetPackManager: AssetPackManager = AssetPackManagerFactory.getInstance(context)
    private val baseAssetPaths = context.assets.list(IMAGE_DIRECTORY)
        .orEmpty()
        .mapTo(mutableSetOf()) { "$IMAGE_DIRECTORY/$it" }
    private val _location = MutableStateFlow(PoseImageAssetLocation())
    val location: StateFlow<PoseImageAssetLocation> = _location.asStateFlow()

    private val listener = AssetPackStateUpdateListener(::handleState)

    init {
        assetPackManager.registerListener(listener)
        refreshLocation()
    }

    fun resolveImagePath(value: String, location: PoseImageAssetLocation): String? {
        if (!value.startsWith(ANDROID_ASSET_URI)) return value
        val assetPath = value.removePrefix(ANDROID_ASSET_URI)
        if (assetPath in baseAssetPaths) return value
        val packAssetsPath = location.packAssetsPath ?: return null
        return File(packAssetsPath, assetPath).takeIf(File::exists)?.absolutePath
    }

    private fun refreshLocation() {
        if (updatePackLocation()) return
        assetPackManager.getPackStates(listOf(PACK_NAME))
            .addOnSuccessListener { states ->
                val state = states.packStates()[PACK_NAME] ?: return@addOnSuccessListener
                handleState(state)
                if (state.status() in resumableStatuses) requestDownload()
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "state request failed", error)
            }
    }

    private fun requestDownload() {
        assetPackManager.fetch(listOf(PACK_NAME))
            .addOnSuccessListener { states ->
                states.packStates()[PACK_NAME]?.let(::handleState)
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "download request failed", error)
            }
    }

    private fun handleState(state: AssetPackState) {
        if (state.name() != PACK_NAME) return
        Log.i(
            TAG,
            "status=${state.status()} error=${state.errorCode()} downloaded=${state.bytesDownloaded()} total=${state.totalBytesToDownload()}",
        )
        if (state.status() == AssetPackStatus.COMPLETED) updatePackLocation()
    }

    private fun updatePackLocation(): Boolean {
        val assetsPath = assetPackManager.getPackLocation(PACK_NAME)?.assetsPath() ?: return false
        _location.value = PoseImageAssetLocation(packAssetsPath = assetsPath)
        Log.i(TAG, "ready path=$assetsPath")
        return true
    }

    private companion object {
        const val PACK_NAME = "pose_images"
        const val IMAGE_DIRECTORY = "poses"
        const val ANDROID_ASSET_URI = "file:///android_asset/"
        const val TAG = "PoseAssetPack"
        val resumableStatuses = setOf(
            AssetPackStatus.UNKNOWN,
            AssetPackStatus.NOT_INSTALLED,
            AssetPackStatus.FAILED,
            AssetPackStatus.CANCELED,
        )
    }
}
