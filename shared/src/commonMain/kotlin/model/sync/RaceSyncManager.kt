package model.sync

import model.RaceEntity
import model.SubraceEntity

expect class RaceSyncManager {
    suspend fun postRace(race: RaceEntity)
    suspend fun deleteRace(id: Int)
    suspend fun postRaceFeatureCrossRef(featureId: Int, raceId: Int)
    suspend fun deleteRaceFeatureCrossRef(featureId: Int, raceId: Int)
    suspend fun postSubraceFeatureCrossRef(subraceId: Int, featureId: Int)
    suspend fun deleteSubraceFeatureCrossRef(subraceId: Int, featureId: Int)
    suspend fun postRaceSubraceCrossRef(subraceId: Int, raceId: Int)
    suspend fun postSubrace(subrace: SubraceEntity)
    suspend fun deleteRaceSubraceCrossRef(raceId: Int, subraceId: Int)
    suspend fun deleteSubrace(id: Int)
}