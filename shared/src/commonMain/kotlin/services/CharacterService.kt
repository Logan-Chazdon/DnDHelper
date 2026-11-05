package services

import converters.UnfilledCharacterSerializer
import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.*
import model.*
import model.choiceEntities.BackgroundChoiceEntity
import model.choiceEntities.ClassChoiceEntity
import model.choiceEntities.RaceChoiceEntity
import model.choiceEntities.SubraceChoiceEntity
import ui.preferences.navigateToRoot

class CharacterService(client: HttpClient) : Service(client = client) {
    private enum class Paths(val path: String) {
        AllCharacters("$PATH/getLiveCharacters"),
        LiveCharacter("$PATH/getLiveCharacter"),
        PostCharacter("$PATH/postCharacter"),
        DeleteCharacter("$PATH/deleteCharacter"),
        SetHp("$PATH/setHp"),
        UpdateDeathSaveSuccesses("$PATH/updateDeathSaveSuccesses"),
        UpdateDeathSaveFailures("$PATH/updateDeathSaveFailures"),
        InsertSpellSlots("$PATH/insertSpellSlots"),
        ChangeName("$PATH/changeName"),
        ChangePersonalityTraits("$PATH/changePersonalityTraits"),
        ChangeIdeals("$PATH/changeIdeals"),
        ChangeBonds("$PATH/changeBonds"),
        ChangeNotes("$PATH/changeNotes"),
        ChangeFlaws("$PATH/changeFlaws"),
        Heal("$PATH/heal"),
        Damage("$PATH/damage"),
        SetTemp("$PATH/setTemp"),
        AddClass("$PATH/addClass"),
        RemoveClass("$PATH/removeClass"),
        AddClassChoice("$PATH/addClassChoice"),
        AddRace("$PATH/addRace"),
        AddSubrace("$PATH/addSubrace"),
        AddSubraceChoice("$PATH/addSubraceChoice"),
        AddRaceChoice("$PATH/addRaceChoice"),
        RaceChoiceData("$PATH/raceChoiceData"),
        SubraceChoiceData("$PATH/subraceChoiceData"),
        GetNumPreped("$PATH/numberOfPreparedSpells"),
        ClassFeatures("$PATH/classFeatures"),
        PactMagicSpells("$PATH/pactMagicSpells"),
        PactSlots("$PATH/pactSlots"),
        FeatureChoiceChosen("$PATH/featureChoiceChosen"),
        IsFeatureActive("$PATH/isFeatureActive"),
        AllSpellsByList("$PATH/allSpellsByList"),
        UpdateBackpack("$PATH/updateBackpack"),
        Backpack("$PATH/backpack"),
        FeatChoiceChosen("$PATH/featChoiceChosen"),
        ClassFeats("$PATH/classFeats"),
        SpellCastingForClass("$PATH/spellCastingForClass"),
        SpellCastingForSubclass("$PATH/spellCastingForSubclass"),
        ClassChoice("$PATH/classChoice"),
        InsertPactMagicState("$PATH/insertPactMagicState"),
        AddSubclass("$PATH/addSubclass"),
        InsertFeatureChoice("$PATH/insertFeatureChoice"),
        AddClassSpell("$PATH/addClassSpell"),
        AddSubclassSpell("$PATH/addSubclassSpell"),
        AddClassFeat("$PATH/addClassFeat"),
        InsertBackgroundChoice("$PATH/insertBackgroundChoice"),
        AddBackground("$PATH/addBackground"),
        BackgroundChoice("$PATH/backgroundChoice"),
        DeleteClass("$PATH/deleteClass"),
        CharacterClasses("$PATH/characterClasses"),
        UnfilledCharacter("$PATH/unfilledCharacter"),
        ResetClassSpells("$PATH/resetClassSpells"),
        CharacterClassNameLevel("$PATH/characterClassNameLevel"),
        InsertCharacterFeatureState("$PATH/insertCharacterFeatureState"),
        InsertFeatChoiceChoice("$PATH/insertFeatChoiceChoice"),
        FeatFeaturesWithoutOptions("$PATH/featFeaturesWithoutOptions"),
        InfusionIndex("$PATH/infusionIndex"),
        CharacterClassesLive("$PATH/characterClassesLive")
    }

    companion object {
        const val PATH = "character"
    }

    /**This method emits mostly empty character objects for the main character list display do not count on the rest of the data.
     */
    fun getAllCharacters(): Flow<List<Character>> {
        return flow {
            client.wss(
                method = HttpMethod.Get,
                host = apiUrl,
                port = targetPort,
                path = Paths.AllCharacters.path
            ) {
                while (true) {
                    val textData = incoming.receive() as? Frame.Text
                    val jsonList = textData?.readText()?.let { format.decodeFromString<JsonArray>(it) }
                    val characters = mutableListOf<Character>()

                    jsonList?.forEach {
                        val item = UnfilledCharacterSerializer.deserialize(
                            it.toString(), format
                        )

                        val classes = getFrom(Paths.CharacterClassNameLevel.path) {
                            append("id", item.id.toString())
                        }.bodyAsText()

                        format.decodeFromString<JsonArray>(classes).forEach { clazz ->
                            val name = clazz.jsonObject["name"]?.jsonPrimitive?.content ?: ""
                            val level = clazz.jsonObject["level"]?.jsonPrimitive?.intOrNull ?: 0
                            item.classes[name] = Class(name = name, level = level)
                        }

                        characters.add(
                            item
                        )
                    }

                    emit(characters)
                }
            }
        }.catch { exception ->
            when(exception) {
                is ClosedReceiveChannelException -> {
                    navigateToRoot(null)
                }
                else -> { throw exception}
            }
        }
    }

    suspend fun postCharacter(character: CharacterEntity): Long {
        val id = client.post {
            url {
                protocol= URLProtocol.HTTPS
                host = apiUrl
                port = targetPort
                path(Paths.PostCharacter.path)
            }
            contentType(ContentType.Application.Json)
            setBody(format.encodeToString(character))
        }.bodyAsText()
        return id.toLong()
    }

    suspend fun deleteCharacter(id: Int) {
        client.delete {
            url {
                protocol= URLProtocol.HTTPS
                host = apiUrl
                port = targetPort
                path("${Paths.DeleteCharacter.path}/$id")
            }
        }
    }

    fun findLiveCharacterWithoutListChoices(id: Int): Flow<Character> {
        return flow {
            client.wss(
                method = HttpMethod.Get,
                host = apiUrl,
                port = targetPort,
                path = Paths.LiveCharacter.path
            ) {
                while (true) {
                    send(Frame.Text(id.toString()))
                    val othersMessage = incoming.receive() as? Frame.Text
                    println(othersMessage?.readText())
                    if (othersMessage?.readText() != "received") {
                        val character = UnfilledCharacterSerializer.deserialize(
                            othersMessage!!.readText(),
                            format
                        )
                        emit(character)
                    }
                }
            }
        }
    }


    suspend fun setHp(id: Int, hp: Int) {
        postTo(Paths.SetHp.path) {
            put("id", id)
            put("hp", hp)
        }
    }

    suspend fun updateDeathSaveSuccesses(id: Int, it: Int) =
        postTo(Paths.UpdateDeathSaveSuccesses.path) {
            put("id", id)
            put("successes", it)
        }


    suspend fun updateDeathSaveFailures(id: Int, it: Int) =
        postTo(Paths.UpdateDeathSaveFailures.path) {
            put("id", id)
            put("failures", it)
        }


    suspend fun insertSpellSlots(spellSlots: List<Resource>, id: Int) {
        postTo(Paths.InsertSpellSlots.path) {
            putJsonArray("spellSlots") {
                spellSlots.forEach {
                    add(format.encodeToJsonElement(it))
                }
            }
            put("id", id)
        }
    }

    suspend fun removeCharacterClassSpellCrossRefs(classId: Int, characterId: Int) {
        deleteFrom(Paths.ResetClassSpells.path) {
            append("classId", classId.toString())
            append("characterId", characterId.toString())
        }
    }

    suspend fun getNumOfPreparedSpells(classId: Int, characterId: Int): Int {
        return getFrom(Paths.GetNumPreped.path) {
            append("classId", classId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText().toIntOrNull() ?: 0
    }

    suspend fun changeName(name: String, id: Int) {
        postTo(Paths.ChangeName.path) {
            put("name", name)
            put("id", id)
        }
    }

    suspend fun setPersonalityTraits(it: String, id: Int) {
        postTo(Paths.ChangePersonalityTraits.path) {
            put("it", it)
            put("id", id)
        }
    }

    suspend fun setIdeals(it: String, id: Int) {
        postTo(Paths.ChangeIdeals.path) {
            put("it", it)
            put("id", id)
        }
    }

    suspend fun setNotes(it: String, id: Int) {
        postTo(Paths.ChangeNotes.path) {
            put("it", it)
            put("id", id)
        }
    }

    suspend fun setFlaws(it: String, id: Int) {
        postTo(Paths.ChangeFlaws.path) {
            put("it", it)
            put("id", id)
        }
    }

    suspend fun setBonds(it: String, id: Int) {
        postTo(Paths.ChangeBonds.path) {
            put("it", it)
            put("id", id)
        }
    }

    suspend fun damage(id: Int, damage: Int) {
        postTo(Paths.Damage.path) {
            put("damage", damage)
            put("id", id)
        }
    }

    suspend fun heal(id: Int, hp: Int, maxHp: Int) {
        postTo(Paths.Heal.path) {
            put("hp", hp)
            put("maxHp", maxHp)
            put("id", id)
        }
    }

    suspend fun setTemp(id: Int, temp: Int) {
        postTo(Paths.SetTemp.path) {
            put("temp", temp)
            put("id", id)
        }
    }

    suspend fun getClassFeatures(classId: Int, maxLevel: Int): MutableList<Feature> {
        return format.decodeFromString(getFrom(Paths.ClassFeatures.path) {
            append("classId", classId.toString())
            append("maxLevel", maxLevel.toString())
        }.bodyAsText())
    }

    suspend fun getPactMagicSpells(characterId: Int, classId: Int): MutableList<Spell> {
        return format.decodeFromString(getFrom(Paths.PactMagicSpells.path) {
            append("characterId", characterId.toString())
            append("classId", classId.toString())
        }.bodyAsText())
    }

    suspend fun getCharacterPactSlots(classId: Int, characterId: Int): Int {
        return getFrom(Paths.PactSlots.path) {
            append("classId", classId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText().toIntOrNull() ?: 0
    }

    suspend fun getCharactersClasses(characterId: Int): MutableMap<String, Class> {
        val response = getFrom(Paths.CharacterClasses.path) {
            append("characterId", characterId.toString())
        }.bodyAsText()
        return format.decodeFromString(response)
    }

    suspend fun findCharacterWithoutListChoices(id: Int): Character {
        return UnfilledCharacterSerializer.deserialize(getFrom(Paths.UnfilledCharacter.path) {
            append("characterId", id.toString())
        }.bodyAsText(), format)
    }

    /**
     * @return Integer in pair represents [model.choiceEntities.FeatureChoiceChoiceEntity.index]
     */
    suspend fun getFeatureChoiceChosen(choiceId: Int, characterId: Int, index: Int?): List<Pair<Int, Feature>> {
        return format.decodeFromString(getFrom(Paths.FeatureChoiceChosen.path) {
            append("choiceId", choiceId.toString())
            append("characterId", characterId.toString())
            append("index", index.toString())
        }.bodyAsText())
    }

    suspend fun isFeatureActive(featureId: Int, characterId: Int, featureIndex: Int): Boolean {
        return getFrom(Paths.IsFeatureActive.path) {
            append("featureId", featureId.toString())
            append("characterId", characterId.toString())
            append("featureIndex", featureIndex.toString())
        }.bodyAsText().toIntOrNull() == 1
    }

    suspend fun getAllSpellsByList(id: Int, classIdsByName: List<Int>): Map<Spell, Boolean?> {
        val serverJson = getFrom(Paths.AllSpellsByList.path) {
            append("id", id.toString())
            append("classIds", format.encodeToString(classIdsByName))
        }.bodyAsText()
        if(serverJson == "[[]]") return emptyMap()
        return format.decodeFromString(serverJson)
    }

    suspend fun insertCharacterRaceCrossRef(id: Int, raceId: Int) {
        postTo(Paths.AddRace.path) {
            put("characterId", id)
            put("raceId", raceId)
        }
    }

    suspend fun insertCharacterBackPack(backpack: Backpack, id: Int) {
        postTo(Paths.UpdateBackpack.path) {
            put("backpack", format.encodeToString(backpack))
            put("id", id.toString())
        }
    }

    suspend fun getCharacterBackPack(id: Int): Backpack {
        return format.decodeFromString(getFrom(Paths.Backpack.path) {
            append("id", id.toString())
        }.bodyAsText())
    }

    suspend fun getFeatChoiceChosen(characterId: Int, choiceId: Int): List<Feat> {
        return format.decodeFromString(getFrom(Paths.FeatChoiceChosen.path) {
            append("characterId", characterId.toString())
            append("choiceId", choiceId.toString())
        }.bodyAsText())
    }

    suspend fun getClassFeats(classId: Int, characterId: Int): MutableList<Feat> {
        return format.decodeFromString(getFrom(Paths.ClassFeats.path) {
            append("classId", classId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText())
    }

    suspend fun getSpellCastingSpellsForClass(characterId: Int, classId: Int): Map<Spell, Boolean?> {
        val serverJson = getFrom(Paths.SpellCastingForClass.path) {
            append("classId", classId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText()

        if(serverJson == "null") return emptyMap()
        return format.decodeFromString(serverJson)
    }

    suspend fun getSpellCastingSpellsForSubclass(characterId: Int, subclassId: Int): Map<Spell, Boolean?> {
        return format.decodeFromString(getFrom(Paths.SpellCastingForSubclass.path) {
            append("subclassId", subclassId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText())
    }

    suspend fun getClassChoiceData(characterId: Int, classId: Int): ClassChoiceEntity {
        return format.decodeFromString(getFrom(Paths.ClassChoice.path) {
            append("classId", classId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText())
    }

    suspend fun insertPactMagicStateEntity(characterId: Int, classId: Int, slotsCurrentAmount: Int) {
        postTo(Paths.InsertPactMagicState.path) {
            put("characterId", characterId)
            put("classId", classId)
            put("slotsCurrentAmount", slotsCurrentAmount)
        }
    }

    suspend fun insertCharacterSubraceCrossRef(characterId: Int, subraceId: Int) {
        postTo(Paths.AddSubrace.path) {
            put("characterId", characterId)
            put("subraceId", subraceId)
        }
    }

    suspend fun insertSubraceChoiceEntity(subraceChoiceEntity: SubraceChoiceEntity) {
        postTo(Paths.AddSubraceChoice.path) {
            put("characterId", subraceChoiceEntity.characterId)
            put("subraceId", subraceChoiceEntity.subraceId)
            put("languageChoice", format.encodeToString(subraceChoiceEntity.languageChoice))
            put("abilityBonusChoice", format.encodeToString(subraceChoiceEntity.abilityBonusChoice))
            put("abilityBonusOverrides", format.encodeToString(subraceChoiceEntity.abilityBonusOverrides))
        }
    }

    suspend fun insertCharacterSubclassCrossRef(subClassId: Int, characterId: Int, classId: Int) {
        postTo(Paths.AddSubclass.path) {
            put("subclassId", subClassId)
            put("characterId", characterId)
            put("classId", classId)
        }
    }

    suspend fun insertFeatureChoiceEntity(featureId: Int, characterId: Int, choiceId: Int, index: Int) {
        postTo(Paths.InsertFeatureChoice.path) {
            put("featureId", featureId)
            put("characterId", characterId)
            put("choiceId", choiceId)
            put("index", index)
        }
    }

    suspend fun insertCharacterClassSpellCrossRef(classId: Int, spellId: Int, characterId: Int, prepared: Boolean?) {
        postTo(Paths.AddClassSpell.path) {
            put("classId", classId)
            put("spellId", spellId)
            put("characterId", characterId)
            put("isPrepared", prepared)
        }
    }

    suspend fun insertSubClassSpellCastingCrossRef(
        subclassId: Int,
        spellId: Int,
        characterId: Int,
        prepared: Boolean?
    ) {
        postTo(Paths.AddSubclassSpell.path) {
            put("subclassId", subclassId)
            put("spellId", spellId)
            put("characterId", characterId)
            put("prepared", prepared)
        }
    }

    suspend fun insertCharacterClassCrossRef(characterId: Int, classId: Int) {
        postTo(Paths.AddClass.path) {
            put("characterId", characterId)
            put("classId", classId)
        }
    }

    suspend fun insertClassChoiceEntity(classChoiceEntity: ClassChoiceEntity) {
        postTo(Paths.AddClassChoice.path) {
            put("classId", classChoiceEntity.classId)
            put("characterId", classChoiceEntity.characterId)
            put("isBaseClass", classChoiceEntity.isBaseClass)
            put("level", classChoiceEntity.level)
            put("tookGold", classChoiceEntity.tookGold)
            put("totalNumOnGoldDie", classChoiceEntity.totalNumOnGoldDie)
            put("abilityImprovementsGranted", format.encodeToString(classChoiceEntity.abilityImprovementsGranted))
            put("proficiencyChoicesByString", format.encodeToString(classChoiceEntity.proficiencyChoicesByString))
        }
    }

    suspend fun insertCharacterClassFeatCrossRef(characterId: Int, featId: Int, classId: Int) {
        postTo(Paths.AddClassFeat.path) {
            put("characterId", characterId)
            put("featId", featId)
            put("classId", classId)
        }
    }

    suspend fun insertBackgroundChoiceEntity(backgroundChoiceEntity: BackgroundChoiceEntity) {
        postTo(Paths.InsertBackgroundChoice.path) {
            put("characterId", backgroundChoiceEntity.characterId)
            put("backgroundId", backgroundChoiceEntity.backgroundId)
            put("languageChoices", format.encodeToString(backgroundChoiceEntity.languageChoices))
        }
    }

    suspend fun insertRaceChoice(raceChoiceEntity: RaceChoiceEntity) {
        postTo(Paths.AddRaceChoice.path) {
            put("id", raceChoiceEntity.characterId)
            put("raceId", raceChoiceEntity.raceId)
            put("languageChoice", format.encodeToString(raceChoiceEntity.languageChoice))
            put("proficiencyChoice", format.encodeToString(raceChoiceEntity.proficiencyChoice))
            put("abilityBonusChoice", format.encodeToString(raceChoiceEntity.abilityBonusChoice))
            put("abilityBonusOverrides", format.encodeToString(raceChoiceEntity.abilityBonusOverrides))
        }
    }

    suspend fun insertCharacterBackgroundCrossRef(backgroundId: Int, characterId: Int) {
        postTo(Paths.AddBackground.path) {
            put("backgroundId", backgroundId)
            put("characterId", characterId)
        }
    }

    suspend fun getRaceChoiceData(raceId: Int, charId: Int): RaceChoiceEntity {
        return format.decodeFromString(getFrom(Paths.RaceChoiceData.path) {
            append("raceId", raceId.toString())
            append("characterId", charId.toString())
        }.bodyAsText())
    }

    suspend fun getSubraceChoiceData(subraceId: Int, charId: Int): SubraceChoiceEntity {
        return format.decodeFromString(getFrom(Paths.SubraceChoiceData.path) {
            append("subraceId", subraceId.toString())
            append("characterId", charId.toString())
        }.bodyAsText())
    }

    suspend fun getBackgroundChoiceData(charId: Int): BackgroundChoiceEntity? {
        return format.decodeFromString(getFrom(Paths.BackgroundChoice.path) {
            append("characterId", charId.toString())
        }.bodyAsText())
    }

    suspend fun removeCharacterClassCrossRef(characterId: Int, classId: Int) {
        deleteFrom(Paths.DeleteClass.path) {
            append("characterId", characterId.toString())
            append("classId", classId.toString())
        }
    }

    suspend fun insertCharacterFeatureState(featureId: Int, characterId: Int, featureIndex: Int, active: Boolean) {
        postTo(Paths.InsertCharacterFeatureState.path) {
            put("featureId", featureId)
            put("characterId", characterId)
            put("isActive", active)
            put("featureIndex", featureIndex)
        }
    }

    suspend fun insertFeatChoiceChoiceEntity(characterId: Int, featId: Int, choiceId: Int) {
        postTo(Paths.InsertFeatChoiceChoice.path) {
            put("characterId", characterId)
            put("featId", featId)
            put("choiceId", choiceId)
        }
    }

    suspend fun getFeatFeaturesWithoutOptions(featId: Int, characterId: Int): List<Feature> {
        return format.decodeFromString(getFrom(Paths.FeatFeaturesWithoutOptions.path) {
            append("featId", featId.toString())
            append("characterId", characterId.toString())
        }.bodyAsText())
    }

    suspend fun getInfusionIndex(characterId: Int, featureId: Int) : Int {
        return getFrom(Paths.InfusionIndex.path) {
            append("characterId", characterId.toString())
            append("featureId", featureId.toString())
        }.bodyAsText().toInt()
    }

    fun getLiveCharacterClasses(id: Int) : Flow<List<Class>>{
        return getWebsocketFlow(id, Paths.CharacterClassesLive.path)
    }
}