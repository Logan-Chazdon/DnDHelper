package model.sync

import android.content.Context
import kotlinx.serialization.json.Json
import model.*
import model.choiceEntities.*
import model.sync.workers.*
import services.PreferenceCookiesStorage

actual class CharacterSyncManager(context: Context, cookieStorage: PreferenceCookiesStorage) : SyncManager(context,
    cookieStorage
) {
    /**Uses Json instead of Gson as it is better at handling overriding field names. */
    actual suspend fun postCharacter(character: CharacterEntity) {
        pushSync<PostCharacterWorker>(Json.encodeToString(character))
    }

    actual suspend fun deleteCharacter(id: Int) {
        pushSync<DeleteCharacterWorker>(gson.toJson(id))
    }

    actual suspend fun updateCharacterName(id: Int, name: String) {
        pushSync<PostCharacterNameWorker>(gson.toJson(Pair(name, id)))
    }

    actual suspend fun updateCharacterTraits(id: Int, name: String) {
        pushSync<PostCharacterTraitsWorker>(gson.toJson(Pair(name, id)))
    }

    actual suspend fun updateCharacterIdeals(id: Int, name: String) {
        pushSync<PostCharacterIdealsWorker>(gson.toJson(Pair(name, id)))
    }

    actual suspend fun updateCharacterBonds(id: Int, name: String) {
        pushSync<PostCharacterBondsWorker>(gson.toJson(Pair(name, id)))
    }

    actual suspend fun updateCharacterFlaws(id: Int, name: String) {
        pushSync<PostCharacterFlawsWorker>(gson.toJson(Pair(name, id)))
    }

    actual suspend fun updateCharacterNotes(id: Int, name: String) {
        pushSync<PostCharacterNotesWorker>(gson.toJson(Pair(name, id)))
    }

    actual suspend fun postPactMagicStateEntity(characterId: Int, classId: Int, slotsCurrentAmount: Int) {
        pushSync<PostCharacterPactMagicStateEntityWorker>(
            gson.toJson(
                PactMagicStateEntity(
                    characterId = characterId,
                    classId = classId,
                    slotsCurrentAmount = slotsCurrentAmount
                )
            )
        )
    }

    actual suspend fun postCharacterSubraceCrossRef(characterId: Int, subraceId: Int) {
        pushSync<PostCharacterSubraceCrossRefWorker>(
            gson.toJson(
                CharacterSubraceCrossRef(
                    subraceId = subraceId,
                    characterId = characterId
                )
            )
        )
    }

    actual suspend fun postSubraceChoiceEntity(subraceChoiceEntity: SubraceChoiceEntity) {
        pushSync<PostSubraceChoiceEntityWorker>(
            gson.toJson(
                subraceChoiceEntity
            )
        )
    }

    actual suspend fun postCharacterSubclassCrossRef(subclassId: Int, characterId: Int, classId: Int) {
        pushSync<PostCharacterSubclassCrossRefWorker>(
            gson.toJson(
                CharacterSubclassCrossRef(
                    subClassId = subclassId,
                    characterId = characterId,
                    classId = classId
                )
            )
        )
    }

    actual suspend fun postFeatureChoiceEntity(featureId: Int, characterId: Int, choiceId: Int, index: Int) {
        pushSync<PostFeatureChoiceEntityWorker>(
            gson.toJson(
                FeatureChoiceChoiceEntity(
                    featureId = featureId,
                    choiceId = choiceId,
                    characterId = characterId,
                    index = index
                )
            )
        )
    }

    actual suspend fun postCharacterClassSpellCrossRef(
        classId: Int,
        spellId: Int,
        characterId: Int,
        isPrepared: Boolean?
    ) {
        pushSync<PostCharacterClassSpellCrossRefWorker>(
            gson.toJson(
                CharacterClassSpellCrossRef(
                    characterId = characterId,
                    classId = classId,
                    spellId = spellId,
                    isPrepared = isPrepared
                )
            )
        )
    }

    actual suspend fun postSubclassSpellCastingSpellCrossRef(
        subclassId: Int,
        spellId: Int,
        characterId: Int,
        isPrepared: Boolean?
    ) {
        pushSync<PostSubclassSpellCastingSpellCrossRefWorker>(gson.toJson(
            SubclassSpellCastingSpellCrossRef(
                subclassId = subclassId,
                spellId = spellId,
                characterId = characterId,
                isPrepared = isPrepared
            )
        ))
    }

    actual suspend fun postCharacterBackPack(backpack: Backpack, characterId: Int) {
        pushSync<PostCharacterBackpackWorker>(gson.toJson(
            CharacterEntity(id = characterId, backpack = backpack)
        ))
    }

    actual suspend fun deleteClassCharacterCrossRef(characterId: Int, classId: Int) {
        pushSync<DeleteClassCharacterCrossRefWorker>(gson.toJson(
            CharacterClassCrossRef(
                characterId = characterId,
                classId = classId
            )
        ))
    }

    actual suspend fun postCharacterClassCrossRef(characterId: Int, classId: Int) {
        pushSync<PostCharacterClassCrossRefWorker>(gson.toJson(
            CharacterClassCrossRef(
                characterId = characterId,
                classId = classId
            )
        ))
    }

    actual suspend fun postClassChoiceEntity(classChoiceEntity: ClassChoiceEntity) {
        pushSync<PostClassChoiceEntityWorker>(gson.toJson(
            classChoiceEntity
        ))
    }

    actual suspend fun postCharacterClassFeatCrossRef(characterId: Int, featId: Int, classId: Int) {
        pushSync<PostCharacterClassFeatCrossRefWorker>(gson.toJson(
            ClassFeatCrossRef(
                characterId = characterId,
                classId = classId,
                featId = featId
            )
        ))
    }

    actual suspend fun postBackgroundChoiceEntity(backgroundChoiceEntity: BackgroundChoiceEntity) {
        pushSync<PostBackgroundChoiceEntityWorker>(gson.toJson(
            backgroundChoiceEntity
        ))
    }

    actual suspend fun postRaceChoice(raceChoiceEntity: RaceChoiceEntity) {
        pushSync<PostRaceChoiceWorker>(gson.toJson(
            raceChoiceEntity
        ))
    }

    actual suspend fun postCharacterRaceCrossRef(id: Int, raceId: Int) {
        pushSync<PostCharacterRaceCrossRefWorker>(gson.toJson(
            CharacterRaceCrossRef(
                raceId = raceId,
                id = id
            )
        ))
    }

    actual suspend fun postCharacterBackgroundCrossRef(backgroundId: Int, characterId: Int) {
        pushSync<PostCharacterBackgroundCrossRefWorker>(gson.toJson(
            CharacterBackgroundCrossRef(
                characterId = characterId,
                backgroundId = backgroundId
            )
        ))
    }

    actual suspend fun postTemp(id: Int?, temp: String) {
        pushSync<PostCharacterTempWorker>(gson.toJson(
            Pair(temp, id)
        ))
    }

    actual suspend fun postHeal(id: Int?, hp: String, maxHp: Int) {
        pushSync<PostCharacterHealWorker>(gson.toJson(
            Triple(id, hp, maxHp)
        ))
    }

    actual suspend fun postHp(id: Int, toInt: Int) {
        pushSync<PostCharacterHpWorker>(gson.toJson(
            Pair(id, toInt)
        ))
    }

    actual suspend fun postDamage(id: Int, toInt: Int) {
        pushSync<PostCharacterDamageWorker>(gson.toJson(
            Pair(id, toInt)
        ))
    }

    actual suspend fun postDeathSaveSuccess(id: Int, sign: Int) {
        pushSync<PostDeathSaveSuccessWorker>(gson.toJson(
            Pair(id, sign)
        ))
    }

    actual suspend fun postDeathSaveFailures(id: Int, sign: Int) {
        pushSync<PostDeathSaveFailureWorker>(gson.toJson(
            Pair(id, sign)
        ))
    }

    actual suspend fun postSpellSlots(spellSlots: List<Resource>, id: Int) {
        pushSync<PostSpellSlotsWorker>(gson.toJson(
            CharacterEntity(
                spellSlots = spellSlots,
                id = id
            )
        ))
    }

    actual suspend fun deleteCharacterClassSpellCrossRefs(classId: Int, characterId: Int) {
        pushSync<DeleteCharacterClassSpellCrossRefsWorker>(gson.toJson(
            Pair(classId, characterId)
        ))
    }

    actual suspend fun postCharacterFeatureState(featureId: Int, characterId: Int, isActive: Boolean, featureIndex: Int) {
        pushSync<PostCharacterFeatureStateWorker>(gson.toJson(
            CharacterFeatureState(
                characterId = characterId,
                featureId = featureId,
                isActive = isActive,
                featureIndex = featureIndex
            )
        ))
    }

    actual suspend fun deleteFeatureFeatureChoice(choiceId: Int, characterId: Int) {
        pushSync<DeleteFeatureFeatureChoiceWorker>(gson.toJson(
            Pair(choiceId, characterId)
        ))
    }

    actual suspend fun postFeatChoiceChoiceEntity(characterId: Int, featId: Int, choiceId: Int) {
        pushSync<PostFeatChoiceChoiceEntityWorker>(gson.toJson(
            FeatChoiceChoiceEntity(
                characterId = characterId,
                choiceId = choiceId,
                featId = featId
            )
        ))
    }
}