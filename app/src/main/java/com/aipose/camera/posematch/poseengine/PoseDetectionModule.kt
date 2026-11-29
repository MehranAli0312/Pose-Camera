package com.aipose.camera.posematch.poseengine

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.util.Log
import androidx.core.content.getSystemService
import com.aipose.camera.posematch.data.pose.PoseLandmarkEngine
import com.google.android.play.core.splitcompat.SplitCompat
import com.google.android.play.core.splitinstall.SplitInstallException
import com.google.android.play.core.splitinstall.SplitInstallHelper
import com.google.android.play.core.splitinstall.SplitInstallManagerFactory
import com.google.android.play.core.splitinstall.SplitInstallRequest
import com.google.android.play.core.splitinstall.SplitInstallSessionState
import com.google.android.play.core.splitinstall.SplitInstallStateUpdatedListener
import com.google.android.play.core.splitinstall.model.SplitInstallErrorCode
import com.google.android.play.core.splitinstall.model.SplitInstallSessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PoseDetectionModule(context: Context) {

    private val appContext = context.applicationContext
    private val manager = SplitInstallManagerFactory.create(appContext)
    private val lock = Any()
    private val _state = MutableStateFlow(if (isInstalled) PoseDetectionState.Ready else PoseDetectionState.Missing)
    val state: StateFlow<PoseDetectionState> = _state.asStateFlow()

    @Volatile
    private var engine: PoseLandmarkEngine? = null

    @Volatile
    private var engineLoadFailed = false

    @Volatile
    private var lastSession: SplitInstallSessionState? = null

    private val listener = SplitInstallStateUpdatedListener { session ->
        if (MODULE_NAME in session.moduleNames()) onSessionUpdate(session)
    }

    private val isInstalled: Boolean
        get() = MODULE_NAME in manager.installedModules

    private val isInProgress: Boolean
        get() = when (_state.value) {
            PoseDetectionState.Starting,
            PoseDetectionState.Installing,
            is PoseDetectionState.Downloading,
                -> true
            else -> false
        }

    init {
        manager.registerListener(listener)
    }

    fun engine(): PoseLandmarkEngine? {
        engine?.let { return it }
        if (_state.value != PoseDetectionState.Ready || engineLoadFailed) return null
        return synchronized(lock) {
            engine ?: loadEngine()?.also { loaded -> engine = loaded }
        }
    }

    fun prefetch() {
        if (isInstalled || isInProgress || _state.value == PoseDetectionState.NeedsConfirmation) return
        if (isOnUnmeteredNetwork()) {
            install()
        } else {
            manager.deferredInstall(listOf(MODULE_NAME))
                .addOnFailureListener { error -> Log.w(TAG, "deferred install failed", error) }
        }
    }

    fun install() {
        if (isInstalled) {
            markReady()
            return
        }
        if (isInProgress) return
        _state.value = PoseDetectionState.Starting
        manager.startInstall(SplitInstallRequest.newBuilder().addModule(MODULE_NAME).build())
            .addOnSuccessListener { sessionId -> if (sessionId == ALREADY_INSTALLED_SESSION) markReady() }
            .addOnFailureListener { error ->
                Log.w(TAG, "install failed", error)
                val errorCode = (error as? SplitInstallException)?.errorCode
                _state.value = if (errorCode == SplitInstallErrorCode.ACTIVE_SESSIONS_LIMIT_EXCEEDED) {
                    _state.value
                } else {
                    PoseDetectionState.Failed(isNetworkError = errorCode == SplitInstallErrorCode.NETWORK_ERROR)
                }
            }
    }

    fun confirm(activity: Activity): Boolean {
        val session = lastSession ?: return false
        return runCatching {
            manager.startConfirmationDialogForResult(session, activity, CONFIRMATION_REQUEST_CODE)
        }.getOrDefault(false)
    }

    private fun onSessionUpdate(session: SplitInstallSessionState) {
        lastSession = session
        _state.value = when (session.status()) {
            SplitInstallSessionStatus.PENDING -> PoseDetectionState.Starting
            SplitInstallSessionStatus.DOWNLOADING -> PoseDetectionState.Downloading(session.progressPercent())
            SplitInstallSessionStatus.DOWNLOADED,
            SplitInstallSessionStatus.INSTALLING,
                -> PoseDetectionState.Installing
            SplitInstallSessionStatus.REQUIRES_USER_CONFIRMATION -> PoseDetectionState.NeedsConfirmation
            SplitInstallSessionStatus.INSTALLED -> {
                markReady()
                return
            }
            SplitInstallSessionStatus.FAILED ->
                PoseDetectionState.Failed(isNetworkError = session.errorCode() == SplitInstallErrorCode.NETWORK_ERROR)
            SplitInstallSessionStatus.CANCELED,
            SplitInstallSessionStatus.CANCELING,
                -> PoseDetectionState.Missing
            else -> _state.value
        }
    }

    private fun markReady() {
        SplitCompat.install(appContext)
        _state.value = PoseDetectionState.Ready
    }

    private fun loadEngine(): PoseLandmarkEngine? = runCatching {
        SplitCompat.install(appContext)
        runCatching { SplitInstallHelper.loadLibrary(appContext, NATIVE_LIBRARY) }
        Class.forName(ENGINE_CLASS)
            .getConstructor(Context::class.java)
            .newInstance(appContext) as PoseLandmarkEngine
    }.onFailure { error ->
        engineLoadFailed = true
        Log.e(TAG, "engine load failed", error)
    }.getOrNull()

    private fun isOnUnmeteredNetwork(): Boolean =
        appContext.getSystemService<ConnectivityManager>()?.isActiveNetworkMetered == false

    private fun SplitInstallSessionState.progressPercent(): Int {
        val total = totalBytesToDownload()
        if (total <= 0L) return 0
        return (bytesDownloaded() * PERCENT / total).toInt().coerceIn(0, PERCENT.toInt())
    }

    private companion object {
        const val MODULE_NAME = "pose_detection"
        const val ENGINE_CLASS = "com.aipose.camera.posematch.posedetection.MlKitPoseLandmarkEngine"
        const val NATIVE_LIBRARY = "xeno_native"
        const val ALREADY_INSTALLED_SESSION = 0
        const val CONFIRMATION_REQUEST_CODE = 4207
        const val PERCENT = 100L
        const val TAG = "PoseDetectionModule"
    }
}
