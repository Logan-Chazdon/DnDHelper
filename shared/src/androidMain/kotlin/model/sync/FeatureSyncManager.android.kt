package model.sync

import android.content.Context
import model.Feature
import model.FeatureChoiceEntity
import model.FeatureChoiceIndexCrossRef
import model.IndexRef
import model.sync.workers.*
import services.PreferenceCookiesStorage

actual class FeatureSyncManager(context: Context, cookieStorage: PreferenceCookiesStorage) : SyncManager(context,
    cookieStorage
) {
    actual suspend fun postFeature(newFeature: Feature) {
        pushSync<PostFeatureWorker>(gson.toJson(
            newFeature
        ))
    }

    actual suspend fun postOptionsFeatureCrossRef(featureId: Int, choiceId: Int) {
        pushSync<PostOptionsFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, choiceId)
        ))
    }

    actual suspend fun postFeatureChoice(apply: FeatureChoiceEntity) {
        pushSync<PostFeatureChoiceWorker>(gson.toJson(apply))
    }

    actual suspend fun deleteFeatureOptionsCrossRef(featureId: Int, id: Int) {
        pushSync<DeleteFeatureOptionsCrossRefWorker>(gson.toJson(
            Pair(id, featureId)
        ))
    }

    actual suspend fun deleteOptionsFeatureCrossRef(featureId: Int, choiceId: Int) {
        pushSync<DeleteOptionsFeatureCrossRefWorker>(gson.toJson(
            Pair(choiceId, featureId)
        ))
    }

    actual suspend fun clearFeatureChoiceIndexRefs(id: Int) {
        pushSync<ClearFeatureChoiceIndexRefsWorker>(gson.toJson(
            id
        ))
    }

    actual suspend fun postFeatureChoiceIndexCrossRef(
        choiceId: Int,
        index: String,
        levels: List<Int>?,
        classes: List<String>?,
        schools: List<String>?
    ) {
        pushSync<PostFeatureChoiceIndexCrossRefWorker>(gson.toJson(
            FeatureChoiceIndexCrossRef(
                choiceId = choiceId,
                index = index,
                levels = levels,
                classes = classes,
                schools = schools
            )
        ))
    }

    actual suspend fun postIndexRef(index: String, ids: List<Int>) {
        pushSync<PostIndexRefWorker>(gson.toJson(
            IndexRef(
                index = index,
                ids = ids
            )
        ))
    }

    actual suspend fun deleteIdFromRef(id: Int, ref: String) {
        pushSync<DeleteIdFromRefWorker>(gson.toJson(
            Pair(ref, id)
        ))
    }

    actual suspend fun postFeatureSpellCrossRef(spellId: Int, featureId: Int) {
        pushSync<PostFeatureSpellCrossRefWorker>(gson.toJson(
            Pair(spellId, featureId)
        ))
    }

    actual suspend fun deleteFeatureSpellCrossRef(spellId: Int, featureId: Int) {
        pushSync<DeleteFeatureSpellCrossRefWorker>(gson.toJson(
            Pair(spellId, featureId)
        ))
    }
}