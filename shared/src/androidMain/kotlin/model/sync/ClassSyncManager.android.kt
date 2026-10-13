package model.sync

import android.content.Context
import model.ClassEntity
import model.SubclassEntity
import model.sync.workers.*
import services.PreferenceCookiesStorage

actual class ClassSyncManager(context: Context, cookieStorage: PreferenceCookiesStorage) : SyncManager(context,
    cookieStorage
) {
    actual suspend fun postClass(apply: ClassEntity) {
        pushSync<PostClassWorker>(gson.toJson(
            apply
        ))
    }

    actual suspend fun deleteClass(id: Int) {
        pushSync<DeleteClassWorker>(gson.toJson(
            id
        ))
    }

    actual suspend fun postClassFeatureCrossRef(featureId: Int, id: Int) {
        pushSync<PostClassFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, id)
        ))
    }

    actual suspend fun postSubclass(apply: SubclassEntity) {
        pushSync<PostSubclassWorker>(gson.toJson(
            apply
        ))
    }

    actual suspend fun deleteSubclassFeatureCrossRef(subclassId: Int, featureId: Int) {
        pushSync<DeleteSubclassFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, subclassId)
        ))
    }

    actual suspend fun postSubclassFeatureCrossRef(subclassId: Int, featureId: Int) {
        pushSync<PostSubclassFeatureCrossRefWorker>(gson.toJson(
            Pair(featureId, subclassId)
        ))
    }

    actual suspend fun postClassSubclassCrossRef(classId: Int, subclassId: Int) {
        pushSync<PostClassSubclassCrossRefWorker>(gson.toJson(
            Pair(classId, subclassId)
        ))
    }

    actual suspend fun deleteClassFeatureCrossRef(classId: Int, featureId: Int) {
        pushSync<DeleteClassFeatureCrossRefWorker>(gson.toJson(
            Pair(classId, featureId)
        ))
    }

    actual suspend fun deleteClassSubclassCrossRef(classId: Int, subclassId: Int) {
        pushSync<DeleteClassSubclassCrossRefWorker>(gson.toJson(
            Pair(classId, subclassId)
        ))
    }

    actual suspend fun deleteSubclass(subclassId: Int) {
        pushSync<DeleteSubclassWorker>(gson.toJson(
            subclassId
        ))
    }
}