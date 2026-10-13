package model.sync

import android.content.Context
import model.Spell
import model.sync.workers.DeleteClassSpellCrossRefWorker
import model.sync.workers.DeleteSpellWorker
import model.sync.workers.PostClassSpellCrossRefWorker
import model.sync.workers.PostSpellWorker
import services.PreferenceCookiesStorage

actual class SpellSyncManager(context: Context, cookieStorage: PreferenceCookiesStorage) : SyncManager(context,
    cookieStorage
){
    actual suspend fun postSpell(spell: Spell) {
        pushSync<PostSpellWorker>(gson.toJson(
            spell
        ))
    }

    actual suspend fun deleteClassSpellCrossRef(classId: Int, spellId: Int) {
        pushSync<DeleteClassSpellCrossRefWorker>(gson.toJson(
            Pair(spellId, classId)
        ))
    }

    actual suspend fun postClassSpellCrossRef(classId: Int, spellId: Int) {
        pushSync<PostClassSpellCrossRefWorker>(gson.toJson(
            Pair(spellId, classId)
        ))
    }

    actual suspend fun deleteSpellById(id: Int) {
        pushSync<DeleteSpellWorker>(gson.toJson(
            id
        ))
    }
}