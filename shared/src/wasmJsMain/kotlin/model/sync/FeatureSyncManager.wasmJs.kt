package model.sync

import model.Feature
import model.FeatureChoiceEntity

actual class FeatureSyncManager {
    actual suspend fun postFeature(newFeature: Feature) {
    }

    actual suspend fun postOptionsFeatureCrossRef(featureId: Int, choiceId: Int) {
    }

    actual suspend fun postFeatureChoice(apply: FeatureChoiceEntity) {
    }

    actual suspend fun deleteFeatureOptionsCrossRef(featureId: Int, id: Int) {
    }

    actual suspend fun deleteOptionsFeatureCrossRef(featureId: Int, choiceId: Int) {
    }

    actual suspend fun clearFeatureChoiceIndexRefs(id: Int) {
    }

    actual suspend fun postFeatureChoiceIndexCrossRef(
        choiceId: Int,
        index: String,
        levels: List<Int>?,
        classes: List<String>?,
        schools: List<String>?
    ) {
    }

    actual suspend fun postIndexRef(index: String, ids: List<Int>) {
    }

    actual suspend fun deleteIdFromRef(id: Int, ref: String) {
    }

    actual suspend fun postFeatureSpellCrossRef(spellId: Int, featureId: Int) {
    }

    actual suspend fun deleteFeatureSpellCrossRef(spellId: Int, featureId: Int) {
    }
}