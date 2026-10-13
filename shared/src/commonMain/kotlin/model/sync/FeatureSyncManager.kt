package model.sync

import model.Feature
import model.FeatureChoiceEntity

expect class FeatureSyncManager {
    suspend fun postFeature(newFeature: Feature)
    suspend fun postOptionsFeatureCrossRef(featureId: Int, choiceId: Int)
    suspend fun postFeatureChoice(apply: FeatureChoiceEntity)
    suspend fun deleteFeatureOptionsCrossRef(featureId: Int, id: Int)
    suspend fun deleteOptionsFeatureCrossRef(featureId: Int, choiceId: Int)
    suspend fun clearFeatureChoiceIndexRefs(id: Int)
    suspend fun postFeatureChoiceIndexCrossRef(
        choiceId: Int,
        index: String,
        levels: List<Int>?,
        classes: List<String>?,
        schools: List<String>?
    )

    suspend fun postIndexRef(index: String, ids: List<Int>)
    suspend fun deleteIdFromRef(id: Int, ref: String)
    suspend fun postFeatureSpellCrossRef(spellId: Int, featureId: Int)
    suspend fun deleteFeatureSpellCrossRef(spellId: Int, featureId: Int)
}