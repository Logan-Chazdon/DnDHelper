package model.sync

import model.Spell

actual class SpellSyncManager {
    actual suspend fun postSpell(spell: Spell) {
    }

    actual suspend fun deleteClassSpellCrossRef(classId: Int, spellId: Int) {
    }

    actual suspend fun postClassSpellCrossRef(classId: Int, spellId: Int) {
    }

    actual suspend fun deleteSpellById(id: Int) {
    }
}