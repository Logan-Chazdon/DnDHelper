package model.sync

import model.Backpack
import model.CharacterEntity
import model.Resource
import model.choiceEntities.BackgroundChoiceEntity
import model.choiceEntities.ClassChoiceEntity
import model.choiceEntities.RaceChoiceEntity
import model.choiceEntities.SubraceChoiceEntity


/**
 * This object does nothing as the web platform does not need syncing.
*/
actual class CharacterSyncManager {
    actual suspend fun postCharacter(character: CharacterEntity) {
    }

    actual suspend fun deleteCharacter(id: Int) {
    }

    actual suspend fun updateCharacterName(id: Int, name: String) {
    }

    actual suspend fun updateCharacterTraits(id: Int, name: String) {
    }

    actual suspend fun updateCharacterIdeals(id: Int, name: String) {
    }

    actual suspend fun updateCharacterBonds(id: Int, name: String) {
    }

    actual suspend fun updateCharacterFlaws(id: Int, name: String) {
    }

    actual suspend fun updateCharacterNotes(id: Int, name: String) {
    }

    actual suspend fun postPactMagicStateEntity(characterId: Int, classId: Int, slotsCurrentAmount: Int) {
    }

    actual suspend fun postCharacterSubraceCrossRef(characterId: Int, subraceId: Int) {
    }

    actual suspend fun postSubraceChoiceEntity(subraceChoiceEntity: SubraceChoiceEntity) {
    }

    actual suspend fun postCharacterSubclassCrossRef(subclassId: Int, characterId: Int, classId: Int) {
    }

    actual suspend fun postFeatureChoiceEntity(featureId: Int, characterId: Int, choiceId: Int, index: Int) {
    }

    actual suspend fun postCharacterClassSpellCrossRef(
        classId: Int,
        spellId: Int,
        characterId: Int,
        isPrepared: Boolean?
    ) {
    }

    actual suspend fun postSubclassSpellCastingSpellCrossRef(
        subclassId: Int,
        spellId: Int,
        characterId: Int,
        isPrepared: Boolean?
    ) {
    }

    actual suspend fun postCharacterBackPack(backpack: Backpack, characterId: Int) {
    }

    actual suspend fun deleteClassCharacterCrossRef(characterId: Int, classId: Int) {
    }

    actual suspend fun postCharacterClassCrossRef(characterId: Int, classId: Int) {
    }

    actual suspend fun postClassChoiceEntity(classChoiceEntity: ClassChoiceEntity) {
    }

    actual suspend fun postCharacterClassFeatCrossRef(characterId: Int, featId: Int, classId: Int) {
    }

    actual suspend fun postBackgroundChoiceEntity(backgroundChoiceEntity: BackgroundChoiceEntity) {
    }

    actual suspend fun postRaceChoice(raceChoiceEntity: RaceChoiceEntity) {
    }

    actual suspend fun postCharacterRaceCrossRef(id: Int, raceId: Int) {
    }

    actual suspend fun postCharacterBackgroundCrossRef(backgroundId: Int, characterId: Int) {
    }

    actual suspend fun postTemp(id: Int?, temp: String) {
    }

    actual suspend fun postHeal(id: Int?, hp: String, maxHp: Int) {
    }

    actual suspend fun postHp(id: Int, toInt: Int) {
    }

    actual suspend fun postDamage(id: Int, toInt: Int) {
    }

    actual suspend fun postDeathSaveSuccess(id: Int, sign: Int) {
    }

    actual suspend fun postDeathSaveFailures(id: Int, sign: Int) {
    }

    actual suspend fun postSpellSlots(spellSlots: List<Resource>, id: Int) {
    }

    actual suspend fun deleteCharacterClassSpellCrossRefs(classId: Int, characterId: Int) {
    }

    actual suspend fun postCharacterFeatureState(featureId: Int, characterId: Int, isActive: Boolean, featureIndex: Int) {
    }

    actual suspend fun deleteFeatureFeatureChoice(choiceId: Int, characterId: Int) {
    }

    actual suspend fun postFeatChoiceChoiceEntity(characterId: Int, featId: Int, choiceId: Int) {
    }
}