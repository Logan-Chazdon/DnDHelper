package model.database.daos

import androidx.room.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.launch
import model.*
import model.pojos.NameAndIdPojo

@Dao
actual abstract class SubraceDao : FilledFeatureDao() {
    @Query("SELECT * FROM subraces WHERE id = :id")
    protected abstract fun getUnfilledSubrace(id: Int): Flow<SubraceEntity>

    actual fun getSubrace(id: Int): Flow<Subrace> {
        return getUnfilledSubrace(id).transform { entity ->
            if (entity != null) {
                GlobalScope.launch {
                    emit(Subrace(entity, getSubraceTraits(id), null))
                }
            }
        }
    }


    @Query(
        """SELECT * FROM featChoices
JOIN SubraceFeatChoiceCrossRef ON SubraceFeatChoiceCrossRef.featChoiceId IS featChoices.id
WHERE SubraceFeatChoiceCrossRef.subraceId IS :id
    """
    )
    abstract fun getSubraceFeatChoices(id: Int): List<FeatChoiceEntity>


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract fun insertSubclassOrIgnore(subClass: SubclassEntityTable): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertSubraceFeatChoiceCrossRef(subraceFeatChoiceCrossRef: SubraceFeatChoiceCrossRef)


    @Transaction
    @RewriteQueriesToDropUnusedColumns
    @Query(
        """SELECT * FROM features 
JOIN SubraceFeatureCrossRef ON features.featureId IS SubraceFeatureCrossRef.featureId 
WHERE subraceId IS :subraceId"""
    )
    protected abstract fun getSubraceFeatures(subraceId: Int): List<Feature>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract fun insertSubraceOrIgnore(subrace: SubraceEntityTable): Long

    actual suspend fun insertSubrace(subrace: SubraceEntity): Int {
        val id = insertSubraceOrIgnore(subrace.asTable()).toInt()
        if(id == -1) {
            updateSubrace(subrace.asTable())
            return subrace.id
        }
        return id
    }

    @Update
    abstract fun updateSubrace(subrace: SubraceEntityTable)

    @Query(
        """SELECT * FROM subraces
JOIN RaceSubraceCrossRef ON RaceSubraceCrossRef.subraceId IS subraces.id
WHERE raceId IS :raceId
    """
    )
    @Transaction
    protected abstract fun getSubraceOptionsWithoutFeatures(raceId: Int): Flow<List<SubraceEntity>>

    @Query(
        """SELECT * FROM features
JOIN SubraceFeatureCrossRef ON SubraceFeatureCrossRef.featureId IS features.featureId
WHERE subraceId IS :subraceId
    """
    )
    protected abstract fun getSubraceTraits(subraceId: Int): List<Feature>

    actual fun bindSubraceOptions(raceId: Int): Flow<MutableList<Subrace>> {
        return channelFlow {
            getSubraceOptionsWithoutFeatures(raceId).collect { entityList ->
                GlobalScope.launch(Dispatchers.IO) {
                    val temp: MutableList<Subrace> = mutableListOf()
                    entityList.forEach { subraceEntity ->
                        val featChoices = mutableListOf<FeatChoice>()
                        getSubraceFeatChoices(subraceEntity.id).forEach {
                            featChoices.add(
                                it.toFeatChoice(
                                    chosen = emptyList(),
                                    from = getFeatChoiceOptions(it.id)
                                )
                            )
                        }
                        val traits = getSubraceTraits(subraceEntity.id)
                        fillOutFeatureListWithoutChosen(traits)
                        temp.add(
                            Subrace(
                                subraceEntity,
                                traits,
                                featChoices
                            )
                        )
                    }
                    send(temp)
                }
            }
        }
    }

    /**
     Returns all feats which belong in the options field of a feature choice.
     Note this uses FeatChoiceCrossRef to fetch the feats. It returns an empty list
     if the choice should use the central feat repository instead.
     */
    @Query("""
SELECT feats.* FROM feats
LEFT JOIN FeatChoiceFeatCrossRef ON FeatChoiceFeatCrossRef.featId IS feats.id
WHERE featChoiceId IS :id""")
    protected abstract fun getFeatChoiceOptions(id: Int) : List<Feat>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertSubraceFeatureCrossRef(subraceFeatureCrossRef: SubraceFeatureCrossRef)
    actual suspend fun insertSubraceFeatureCrossRef(subraceId: Int, featureId: Int) {
        insertSubraceFeatureCrossRef(
            SubraceFeatureCrossRef(subraceId, featureId)
        )
    }

    @Query(
        """SELECT * FROM features 
JOIN SubraceFeatureCrossRef ON features.featureId IS SubraceFeatureCrossRef.featureId 
WHERE subraceId IS :id"""
    )
    actual abstract fun getSubraceLiveFeaturesById(id: Int): Flow<List<Feature>>

    @Delete
    abstract fun removeSubraceFeatureCrossRef(subraceFeatureCrossRef: SubraceFeatureCrossRef)

    @Delete
    abstract fun removeRaceSubraceCrossRef(raceSubraceCrossRef: RaceSubraceCrossRef)


    @Query("DELETE FROM subraces WHERE id = :id")
    actual abstract suspend fun deleteSubrace(id: Int)
    actual suspend fun removeSubraceFeatureCrossRef(subraceId: Int, featureId: Int) {
        removeSubraceFeatureCrossRef(
            SubraceFeatureCrossRef(subraceId, featureId)
        )
    }

    actual suspend fun removeRaceSubraceCrossRef(raceId: Int, subraceId: Int) {
        removeRaceSubraceCrossRef(
            RaceSubraceCrossRef(
                subraceId = subraceId,
                raceId = raceId
            )
        )
    }

    @Query("SELECT * FROM subraces WHERE isHomebrew IS 1")
    actual abstract fun getHomebrewSubraces(): Flow<List<SubraceEntity>>

    @Query("SELECT * FROM SubraceFeatChoiceCrossRef JOIN subraces ON subraces.id IS SubraceFeatChoiceCrossRef.subraceId WHERE isHomebrew")
    abstract fun subraceFeatChoiceTable(): List<SubraceFeatChoiceCrossRef>

    @Query("SELECT * FROM SubraceFeatureCrossRef JOIN subraces ON SubraceFeatureCrossRef.subraceId IS subraces.id WHERE isHomebrew")
    abstract fun subraceFeatureTable(): List<SubraceFeatureCrossRef>

    @Query("SELECT * FROM subraces WHERE isHomebrew")
    abstract fun subraceTable(): List<SubraceEntity>

    @Query("SELECT races.raceName AS name, races.raceId AS id FROM races JOIN RaceSubraceCrossRef ON RaceSubraceCrossRef.raceId IS races.raceId WHERE subraceId IS :id")
    actual abstract fun getSubraceRaces(id: Int): Flow<List<NameAndIdPojo>>
}