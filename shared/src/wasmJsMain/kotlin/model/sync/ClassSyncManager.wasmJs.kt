package model.sync

import model.ClassEntity
import model.SubclassEntity

actual class ClassSyncManager {
    actual suspend fun postClass(apply: ClassEntity) {
    }

    actual suspend fun deleteClass(id: Int) {
    }

    actual suspend fun postClassFeatureCrossRef(featureId: Int, id: Int) {
    }

    actual suspend fun postSubclass(apply: SubclassEntity) {
    }

    actual suspend fun deleteSubclassFeatureCrossRef(subclassId: Int, featureId: Int) {
    }

    actual suspend fun postSubclassFeatureCrossRef(subclassId: Int, featureId: Int) {
    }

    actual suspend fun postClassSubclassCrossRef(classId: Int, subclassId: Int) {
    }

    actual suspend fun deleteClassFeatureCrossRef(classId: Int, featureId: Int) {
    }

    actual suspend fun deleteClassSubclassCrossRef(classId: Int, subclassId: Int) {
    }

    actual suspend fun deleteSubclass(subclassId: Int) {
    }
}