package model.sync

import model.Backpack
import model.CharacterEntity
import model.Resource
import model.choiceEntities.BackgroundChoiceEntity
import model.choiceEntities.ClassChoiceEntity
import model.choiceEntities.RaceChoiceEntity
import model.choiceEntities.SubraceChoiceEntity

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect class CharacterSyncManager {
    suspend fun postCharacter(character: CharacterEntity)
    suspend fun deleteCharacter(id: Int)
    suspend fun updateCharacterName(id: Int, name: String)
    suspend fun updateCharacterTraits(id: Int, name: String)
    suspend fun updateCharacterIdeals(id: Int, name: String)
    suspend fun updateCharacterBonds(id: Int, name: String)
    suspend fun updateCharacterFlaws(id: Int, name: String)
    suspend fun updateCharacterNotes(id: Int, name: String)
    suspend fun postPactMagicStateEntity(characterId: Int, classId: Int, slotsCurrentAmount: Int)
    suspend fun postCharacterSubraceCrossRef(characterId: Int, subraceId: Int)
    suspend fun postSubraceChoiceEntity(subraceChoiceEntity: SubraceChoiceEntity)
    suspend fun postCharacterSubclassCrossRef(subclassId: Int, characterId: Int, classId: Int)
    suspend fun postFeatureChoiceEntity(featureId: Int, characterId: Int, choiceId: Int, index : Int)
    suspend fun postCharacterClassSpellCrossRef(classId: Int, spellId: Int, characterId: Int, isPrepared: Boolean?)
    suspend fun postSubclassSpellCastingSpellCrossRef(subclassId: Int, spellId: Int, characterId: Int, isPrepared: Boolean?)
    suspend fun postCharacterBackPack(backpack: Backpack, characterId: Int)
    suspend fun deleteClassCharacterCrossRef(characterId: Int, classId: Int)
    suspend fun postCharacterClassCrossRef(characterId: Int, classId: Int)
    suspend fun postClassChoiceEntity(classChoiceEntity: ClassChoiceEntity)
    suspend fun postCharacterClassFeatCrossRef(characterId: Int, featId: Int, classId: Int)
    suspend fun postBackgroundChoiceEntity(backgroundChoiceEntity: BackgroundChoiceEntity)
    suspend fun postRaceChoice(raceChoiceEntity: RaceChoiceEntity)
    suspend fun postCharacterRaceCrossRef(id: Int, raceId: Int)
    suspend fun postCharacterBackgroundCrossRef(backgroundId: Int, characterId: Int)
    suspend fun postTemp(id: Int?, temp: String)
    suspend fun postHeal(id: Int?, hp: String, maxHp: Int)
    suspend fun postHp(id: Int, toInt: Int)
    suspend fun postDamage(id: Int, toInt: Int)
    suspend fun postDeathSaveSuccess(id: Int, sign: Int)
    suspend fun postDeathSaveFailures(id: Int, sign: Int)
    suspend fun postSpellSlots(spellSlots: List<Resource>, id: Int)
    suspend fun deleteCharacterClassSpellCrossRefs(classId: Int, characterId: Int)
    suspend fun postCharacterFeatureState(featureId: Int, characterId: Int, isActive: Boolean, featureIndex: Int)
    suspend fun deleteFeatureFeatureChoice(choiceId: Int, characterId: Int)
    suspend fun postFeatChoiceChoiceEntity(characterId: Int, featId: Int, choiceId: Int)
}