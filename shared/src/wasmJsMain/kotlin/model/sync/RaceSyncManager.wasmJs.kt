package model.sync

import model.RaceEntity
import model.SubraceEntity

actual class RaceSyncManager {
    actual suspend fun postRace(race: RaceEntity) {
    }

    actual suspend fun deleteRace(id: Int) {
    }

    actual suspend fun postRaceFeatureCrossRef(featureId: Int, raceId: Int) {
    }

    actual suspend fun deleteRaceFeatureCrossRef(featureId: Int, raceId: Int) {
    }

    actual suspend fun postSubraceFeatureCrossRef(subraceId: Int, featureId: Int) {
    }

    actual suspend fun deleteSubraceFeatureCrossRef(subraceId: Int, featureId: Int) {
    }

    actual suspend fun postRaceSubraceCrossRef(subraceId: Int, raceId: Int) {
    }

    actual suspend fun postSubrace(subrace: SubraceEntity) {
    }

    actual suspend fun deleteRaceSubraceCrossRef(raceId: Int, subraceId: Int) {
    }

    actual suspend fun deleteSubrace(id: Int) {
    }
}