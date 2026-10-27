package model.sync

import android.content.Context
import model.BackgroundEntity
import model.sync.workers.DeleteBackgroundWorker
import model.sync.workers.DeleteFeatureFromBackgroundWorker
import model.sync.workers.PostBackgroundFeatureCrossRefWorker
import model.sync.workers.PostBackgroundWorker
import services.PreferenceCookiesStorage

actual class BackgroundSyncManager(context: Context, cookieStorage: PreferenceCookiesStorage) : SyncManager(context,
    cookieStorage
) {
    actual suspend fun postBackground(backgroundEntity: BackgroundEntity) {
        pushSync<PostBackgroundWorker>(gson.toJson(
            backgroundEntity
        ))
    }

    actual suspend fun postBackgroundFeatureCrossRef(backgroundId: Int, featureId: Int) {
        pushSync<PostBackgroundFeatureCrossRefWorker>(gson.toJson(
            Pair(backgroundId, featureId)
        ))
    }

    actual suspend fun deleteBackground(id: Int) {
        pushSync<DeleteBackgroundWorker>(gson.toJson(id))
    }

    actual suspend fun deleteFeatureFromBackground(featureId: Int, backgroundId: Int) {
        pushSync<DeleteFeatureFromBackgroundWorker>(gson.toJson(
            Pair(backgroundId, featureId)
        ))
    }
}