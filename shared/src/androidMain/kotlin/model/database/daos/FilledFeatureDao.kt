package model.database.daos

import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import model.Feature
import model.FeatureChoice
import model.FeatureChoiceEntity
import model.Spell

abstract class FilledFeatureDao {
    protected suspend fun fillOutFeatureListWithoutChosen(features: List<Feature>) {
        features.forEach { feature ->
            feature.spells = getFeatureSpells(feature.featureId)
            feature.choices = getFeatureChoices(feature.featureId).let { choiceEntities ->
                val temp = mutableListOf<FeatureChoice>()
                choiceEntities.forEach { choice ->
                    val filledChoice = FeatureChoice().apply {
                        this.choose = choice.choose
                        this.id = choice.id
                        this.options = getFeatureChoiceOptions(choice.id) as MutableList<Feature>?
                    }
                    filledChoice.options?.let { fillOutFeatureListWithoutChosen(it) }
                    temp.add(
                        filledChoice
                    )
                }
                temp
            }
        }
    }

    //This returns all featureChoices associated with a feature. It doesn't contain the options or the chosen fields.
    @Query(
        """SELECT * FROM FeatureChoiceEntity
JOIN FeatureOptionsCrossRef ON FeatureOptionsCrossRef.id IS FeatureChoiceEntity.id
WHERE FeatureOptionsCrossRef.featureId IS :featureId"""
    )
    abstract suspend fun getFeatureChoices(featureId: Int): List<FeatureChoiceEntity>


    companion object {
        /**This returns all features which belong in the options field of a featureChoice.*/
        private const val OptionFeaturesSql = """
WITH spellDetails AS (SELECT classes, school, level, id FROM spells)        
SELECT DISTINCT features.* FROM features
LEFT JOIN OptionsFeatureCrossRef ON OptionsFeatureCrossRef.featureId IS features.featureId
LEFT JOIN FeatureChoiceIndexCrossRef ON FeatureChoiceIndexCrossRef.choiceId IS :featureChoiceId
LEFT JOIN IndexRef ON LOWER(IndexRef.`index`) IS LOWER(FeatureChoiceIndexCrossRef.`index`)
LEFT JOIN FeatureSpellCrossRef ON FeatureSpellCrossRef.featureId IS features.featureId
LEFT JOIN spellDetails ON spellDetails.id IS FeatureSpellCrossRef.spellId
WHERE (',' || SUBSTR(ids, 2, LENGTH(ids) - 2) || ','
      LIKE '%,' || CAST(features.featureId AS TEXT) || ',%'
         OR ids = '[' || CAST(features.featureId AS TEXT) || ']' OR OptionsFeatureCrossRef.choiceId IS :featureChoiceId)
AND (FeatureChoiceIndexCrossRef.levels = 'null'
OR  FeatureChoiceIndexCrossRef.levels IS NULL
OR FeatureChoiceIndexCrossRef.levels LIKE '%' || spellDetails.level || '%')
AND(FeatureChoiceIndexCrossRef.schools = 'null'
OR  FeatureChoiceIndexCrossRef.schools IS NULL
OR FeatureChoiceIndexCrossRef.schools  LIKE '%' || spellDetails.school || '%' )
AND (FeatureChoiceIndexCrossRef.classes LIKE 'null' OR FeatureChoiceIndexCrossRef.classes IS NULL
OR spellDetails.classes LIKE '%' || SUBSTR(FeatureChoiceIndexCrossRef.classes, 3, LENGTH(FeatureChoiceIndexCrossRef.classes) - 4) || '%')
"""
    }


    @Query(OptionFeaturesSql)
    /**This returns all features which belong in the options field of a featureChoice.*/
    abstract suspend fun getFeatureChoiceOptions(featureChoiceId: Int): List<Feature>

    @Query(OptionFeaturesSql)
    //** This function returns full feature objects for the sole purpose of mapping them to name and id pojos. This is hacky but keeps the SQL the same to reduce bugs. Consider refactoring in the future. */
    protected abstract fun getFeatureChoiceOptionsLiveAsFull(featureChoiceId: Int): Flow<List<Feature>>

    @Query(
        """SELECT * FROM spells
JOIN FeatureSpellCrossRef ON FeatureSpellCrossRef.spellId IS spells.id
WHERE featureId IS :featureId
"""
    )
    abstract suspend fun getFeatureSpells(featureId: Int): List<Spell>?

    @Query(
        """SELECT features.* FROM features
JOIN FeatFeatureCrossRef ON FeatFeatureCrossRef.featureId IS features.featureId
WHERE featId IS :featId
    """
    )
    abstract suspend fun getUnfilledFeatFeatures(featId: Int): List<Feature>
}