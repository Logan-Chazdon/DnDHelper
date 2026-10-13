package model.sync

import model.Spell

expect class SpellSyncManager {
    suspend fun postSpell(spell: Spell)
    suspend fun deleteClassSpellCrossRef(classId: Int, spellId: Int)
    suspend fun postClassSpellCrossRef(classId: Int, spellId: Int)
    suspend fun deleteSpellById(id: Int)
}