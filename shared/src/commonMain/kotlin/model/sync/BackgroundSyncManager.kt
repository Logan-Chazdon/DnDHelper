package model.sync

import model.BackgroundEntity

expect class BackgroundSyncManager {
    suspend fun postBackground(backgroundEntity: BackgroundEntity)
    suspend fun postBackgroundFeatureCrossRef(backgroundId: Int, featureId: Int)
    suspend fun deleteBackground(id: Int)
    suspend fun deleteFeatureFromBackground(featureId: Int, backgroundId: Int)
}