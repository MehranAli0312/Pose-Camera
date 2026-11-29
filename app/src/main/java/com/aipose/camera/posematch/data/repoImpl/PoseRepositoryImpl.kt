package com.aipose.camera.posematch.data.repoImpl

import com.aipose.camera.posematch.data.local.ImportedPoseFileDataSource
import com.aipose.camera.posematch.data.local.PoseAssetDataSource
import com.aipose.camera.posematch.data.local.PoseImageAssetDataSource
import com.aipose.camera.posematch.data.local.PoseImageDataSource
import com.aipose.camera.posematch.data.local.PoseShareDataSource
import com.aipose.camera.posematch.data.local.dao.CustomPoseDao
import com.aipose.camera.posematch.data.local.dto.PoseTemplateDto
import com.aipose.camera.posematch.data.local.entity.CustomPoseEntity
import com.aipose.camera.posematch.data.local.mapper.toDomain
import com.aipose.camera.posematch.data.local.mapper.toFlatLandmarks

import com.aipose.camera.posematch.domain.models.NormalizedPoint
import com.aipose.camera.posematch.poseengine.PoseDetectionModule
import com.aipose.camera.posematch.domain.models.Pose
import com.aipose.camera.posematch.domain.models.PoseJoint
import com.aipose.camera.posematch.domain.repo.PoseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class PoseRepositoryImpl(
    private val assetDataSource: PoseAssetDataSource,
    private val imageAssetDataSource: PoseImageAssetDataSource,
    private val importedFileDataSource: ImportedPoseFileDataSource,
    private val imageDataSource: PoseImageDataSource,
    private val shareDataSource: PoseShareDataSource,
    private val customPoseDao: CustomPoseDao,
    private val poseDetectionModule: PoseDetectionModule
) : PoseRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val bundledPosesLock = Mutex()

    @Volatile
    private var cachedBundledTemplates: List<PoseTemplateDto>? = null

    override fun observePoses(): Flow<List<Pose>> = combine(
        flow { emit(bundledTemplates()) },
        imageAssetDataSource.location,
        customPoseDao.observeAll()
    ) { templates, location, custom ->
        val bundled = templates.mapNotNull { template ->
            imageAssetDataSource.resolveImagePath(template.image, location)?.let(template::toDomain)
        }
        custom.map { entity -> entity.toDomain(decodeLandmarks(entity.landmarksJson)) } + bundled
    }.flowOn(Dispatchers.IO)

    override suspend fun detectLandmarks(imagePath: String): Map<PoseJoint, NormalizedPoint> {
        val bitmap = imageDataSource.decode(imagePath) ?: return emptyMap()
        return poseDetectionModule.engine()?.detect(bitmap) ?: emptyMap()
    }

    override suspend fun importPose(title: String, sourceUri: String): Pose? {
        val imagePath = importedFileDataSource.copyToAppStorage(sourceUri) ?: return null
        val flatLandmarks = detectLandmarks(imagePath).toFlatLandmarks()
        val entity = CustomPoseEntity(
            title = title,
            imagePath = imagePath,
            category = IMPORTED_CATEGORY,
            difficulty = IMPORTED_DIFFICULTY,
            description = "",
            tags = IMPORTED_TAGS,
            landmarksJson = json.encodeToString(flatLandmarks)
        )
        val id = customPoseDao.insert(entity)
        return entity.copy(id = id).toDomain(flatLandmarks)
    }

    override suspend fun shareableImagePath(pose: Pose): String? =
        shareDataSource.shareableFile(pose.imagePath)?.absolutePath

    private suspend fun bundledTemplates(): List<PoseTemplateDto> =
        cachedBundledTemplates ?: bundledPosesLock.withLock {
            cachedBundledTemplates ?: assetDataSource.readTemplates()
                .also { templates -> if (templates.isNotEmpty()) cachedBundledTemplates = templates }
        }

    private fun decodeLandmarks(landmarksJson: String): Map<String, Float> =
        runCatching { json.decodeFromString<Map<String, Float>>(landmarksJson) }
            .getOrDefault(emptyMap())

    private companion object {
        const val IMPORTED_CATEGORY = "imported"
        const val IMPORTED_DIFFICULTY = "normal"
        const val IMPORTED_TAGS = "custom,imported"
    }
}
