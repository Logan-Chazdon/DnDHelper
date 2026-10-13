package model.sync

import model.ClassEntity
import model.SubclassEntity

expect class ClassSyncManager {
    suspend fun postClass(apply: ClassEntity)
    suspend fun deleteClass(id: Int)
    suspend fun postClassFeatureCrossRef(featureId: Int, id: Int)
    suspend fun postSubclass(apply: SubclassEntity)
    suspend fun deleteSubclassFeatureCrossRef(subclassId: Int, featureId: Int)
    suspend fun postSubclassFeatureCrossRef(subclassId: Int, featureId: Int)
    suspend fun postClassSubclassCrossRef(classId: Int, subclassId: Int)
    suspend fun deleteClassFeatureCrossRef(classId: Int, featureId: Int)
    suspend fun deleteClassSubclassCrossRef(classId: Int, subclassId: Int)
    suspend fun deleteSubclass(subclassId: Int)
}