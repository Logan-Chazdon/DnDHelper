package model.sync

import model.BackgroundEntity

actual class BackgroundSyncManager {
    actual suspend fun postBackground(backgroundEntity: BackgroundEntity) {
    }

    actual suspend fun postBackgroundFeatureCrossRef(backgroundId: Int, featureId: Int) {
    }

    actual suspend fun deleteBackground(id: Int) {
    }

    actual suspend fun deleteFeatureFromBackground(featureId: Int, backgroundId: Int) {
    }
}