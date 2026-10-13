package model.sync

import android.content.Context
import model.RaceEntity
import model.SubraceEntity
import model.sync.workers.*
import services.PreferenceCookiesStorage

actual class RaceSyncManager(context: Context, cookieStorage: PreferenceCookiesStorage) : SyncManager(context,
    cookieStorage
){
    actual suspend fun postRace(race: RaceEntity) {
        pushSync<PostRaceWorker>(gson.toJson(
            race
        ))
    }

    actual suspend fun deleteRace(id: Int) {
        pushSync<DeleteRaceWorker>(gson.toJson(
            id
        ))
    }

    actual suspend fun postRaceFeatureCrossRef(featureId: Int, raceId: Int) {
        pushSync<PostRaceFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, raceId)
        ))
    }

    actual suspend fun deleteRaceFeatureCrossRef(featureId: Int, raceId: Int) {
        pushSync<DeleteRaceFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, raceId)
        ))
    }

    actual suspend fun postSubraceFeatureCrossRef(subraceId: Int, featureId: Int) {
        pushSync<PostSubraceFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, subraceId)
        ))
    }

    actual suspend fun deleteSubraceFeatureCrossRef(subraceId: Int, featureId: Int) {
        pushSync<DeleteSubraceFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, subraceId)
        ))
    }

    actual suspend fun postRaceSubraceCrossRef(subraceId: Int, raceId: Int) {
        pushSync<PostRaceSubraceCrossRefWorker>(gson.toJson(
            Pair(subraceId, raceId)
        ))
    }

    actual suspend fun postSubrace(subrace: SubraceEntity) {
        pushSync<PostSubraceWorker>(gson.toJson(subrace))
    }

    actual suspend fun deleteRaceSubraceCrossRef(raceId: Int, subraceId: Int) {
        pushSync<DeleteRaceSubraceCrossRefWorker>(gson.toJson(
            Pair(raceId, subraceId)
        ))
    }

    actual suspend fun deleteSubrace(id: Int) {
        pushSync<DeleteSubraceWorker>(gson.toJson(
            id
        ))
    }
}