package model.database.daos

import kotlinx.coroutines.flow.Flow
import model.Feature
import model.Subrace
import model.SubraceEntity
import model.pojos.NameAndIdPojo

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect abstract class SubraceDao {
    suspend fun insertSubraceFeatureCrossRef(subraceId: Int, featureId: Int)
    fun getSubrace(id: Int): Flow<Subrace>
    suspend fun removeSubraceFeatureCrossRef(subraceId: Int, featureId: Int)
    suspend fun insertSubrace(subrace: SubraceEntity): Int
    fun bindSubraceOptions(raceId: Int) : Flow<MutableList<Subrace>>
    suspend fun removeRaceSubraceCrossRef(raceId: Int, subraceId: Int)
    abstract fun getHomebrewSubraces(): Flow<List<SubraceEntity>>
    abstract fun getSubraceLiveFeaturesById(id: Int): Flow<List<Feature>>
    abstract suspend fun deleteSubrace(id: Int)
    /**@param id The id of the subrace
     * @return all races that have a connection to a given subrace. */
    abstract fun getSubraceRaces(id: Int): Flow<List<NameAndIdPojo>>
}