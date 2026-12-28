package gmail.loganchazdon.dndhelper.model.services

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import gmail.loganchazdon.database.*
import gmail.loganchazdon.dndhelper.model.database.*
import gmail.loganchazdon.dndhelper.model.database.utils.fillOutFeatureList
import gmail.loganchazdon.dndhelper.model.services.utils.sendCollectedDatabaseConnection
import io.ktor.client.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import org.json.JSONArray
import org.json.JSONObject

private val arrayConverter = fun(array: JsonArray): JSONArray {
    return JSONArray(array.toString())
}
private val objectConverter = fun(obj: JsonObject): JSONObject {
    return JSONObject(obj.toString())
}

private fun serializeUnfilledCharacter(sqlResponse: CharacterView): JSONObject {
    val character = JSONObject()

    //Add character data.
    character.put("id", sqlResponse.id)
    character.put("name", sqlResponse.name)
    character.put("bonds", sqlResponse.bonds)
    character.put("flaws", sqlResponse.flaws)
    character.put("notes", sqlResponse.notes)
    character.put("personalityTraits", sqlResponse.personalityTraits)
    character.put("ideals", sqlResponse.ideals)
    character.put("currentHp", sqlResponse.currentHp)
    character.put("tempHp", sqlResponse.tempHp)
    character.put("conditions", arrayConverter(sqlResponse.conditions))
    character.put("resistances", arrayConverter(sqlResponse.resistances))
    character.put("statGenerationMethodIndex", sqlResponse.statGenerationMethodIndex)
    character.put("baseStats", objectConverter(sqlResponse.baseStats))
    character.put("backpack", objectConverter(sqlResponse.backpack))
    character.put("inspiration", sqlResponse.inspiration)
    character.put("positiveDeathSaves", sqlResponse.positiveDeathSaves)
    character.put("negativeDeathSaves", sqlResponse.negativeDeathSaves)
    character.put("spellSlots", arrayConverter(sqlResponse.spellSlots))
    character.put("addedLanguages", arrayConverter(sqlResponse.addedLanguages))
    character.put("addedProficiencies", arrayConverter(sqlResponse.addedProficiencies))

    //Add Race data
    val raceId = sqlResponse.raceId
    if (raceId != null) {
        val race = JSONObject()
        val subrace = JSONObject()
        race.apply {
            put("raceId", raceId)
            put("raceName", sqlResponse.raceName)
            put("groundSpeed", sqlResponse.groundSpeed)
            put("abilityBonuses", sqlResponse.abilityBonuses?.let { arrayConverter(it) })
            put("alignment", sqlResponse.alignment)
            put("age", sqlResponse.age)
            put("size", sqlResponse.size)
            put("sizeDesc", sqlResponse.sizeDesc)
            put("startingProficiencies", sqlResponse.startingProficiencies?.let { arrayConverter(it) })
            put("proficiencyChoices", sqlResponse.proficiencyChoices?.let { arrayConverter(it) })
            put("languages", sqlResponse.languages?.let { arrayConverter(it) })
            put("languageDesc", sqlResponse.languageDesc)
            put("isHomebrew", sqlResponse.isHomebrew)
            put("abcchoose", sqlResponse.abcchoose)
            put("abcfrom", sqlResponse.abcfrom)
            put("abcmaxOccurrencesOfAbility", sqlResponse.abcmaxOccurrencesOfAbility)
            put("abcchosenByString", sqlResponse.abcchosenByString)
        }
        if (sqlResponse.subraceid != null) {
            subrace.apply {
                put("id", sqlResponse.subraceid)
                put("name", sqlResponse.subracename)
                put("abilityBonuses", sqlResponse.subraceabilityBonuses?.let { arrayConverter(it) })
                put("abilityBonusChoice", sqlResponse.subraceabilityBonusChoice?.let { objectConverter(it) })
                put("startingProficiencies", sqlResponse.subracestartingProficiencies?.let { arrayConverter(it) })
                put("languages", sqlResponse.subracelanguages?.let { arrayConverter(it) })
                put("languageChoices", sqlResponse.subracelanguageChoices?.let { arrayConverter(it) })
                put("size", sqlResponse.subracesize)
            }

            race.put("subrace", subrace)
        }
        character.put("race", race)
    }

    val backgroundId = sqlResponse.backgroundid
    if (backgroundId != null) {
        //Add background data
        val background = JSONObject()
        background.apply {
            put("id", backgroundId)
            put("name", sqlResponse.backgroundname)
            put("desc", sqlResponse.backgrounddesc)
            put(
                "spells", sqlResponse.backgroundspells?.let { arrayConverter(it) }
            )
            put("proficiencies", sqlResponse.backgroundproficiencies?.let { arrayConverter(it) })
            put("languages", sqlResponse.backgroundlanguages?.let { arrayConverter(it) })
            put("equipment", sqlResponse.backgroundequipment?.let { arrayConverter(it) })
            put("equipmentChoices", sqlResponse.backgroundequipmentChoices?.let { arrayConverter(it) })
            val langChoices = JSONArray()
            sqlResponse.backgroundLangChoices?.let {
                arrayConverter(it).forEach {
                    val choice = JSONObject()
                    choice.put("chosenByString", it as JSONArray)
                    choice.put("name", "")
                    choice.put("choose", 0)
                    val from = JSONArray()
                    it.forEach {
                        from.put(JSONObject().put("name", it))
                    }
                    choice.put("from", from)
                    langChoices.put(choice)
                }
            }
            put("languageChoices", langChoices)
        }
        character.put("background", background)
    }
    return character
}

private fun serializeCharacterClasses(query: Query<SelectClasses>): JSONObject {
    val classes = JSONObject()
    val sqlResponse = query.executeAsList()

    sqlResponse.forEach { data ->
        val clazz = JSONObject()


        clazz.put("name", data.name)
        clazz.put("id", data.classId)
        clazz.put("isBaseClass", data.isBaseClass)
        clazz.put("abilityImprovementsGranted", arrayConverter(data.abilityImprovementsGranted))
        clazz.put("equipment", arrayConverter(data.equipment))
        clazz.put("equipmentChoices", arrayConverter(data.equipmentChoices))
        clazz.put("hitDie", data.hitDie)
        clazz.put("isHomebrew", data.isHomebrew)
        clazz.put("level", data.level)
        clazz.put("proficiencies", arrayConverter(data.proficiencies))
        clazz.put("proficiencyChoicesByString", arrayConverter(data.proficiencyChoicesByString))
        if (data.spellCasting != null) clazz.put("spellCasting", objectConverter(data.spellCasting))

        if (data.subclassId != null) {
            val subclass = JSONObject()
            subclass.put("subclassId", data.subclassId)
            subclass.put("isHomebrew", data.isHomebrew)
            if (data.subclass_spell_casting != null) subclass.put(
                "spellCasting",
                objectConverter(data.subclass_spell_casting)
            )
            subclass.put("spellAreFree", data.spellAreFree)
            subclass.put("name", data.name)

            clazz.put("subclass", subclass)
        }



        classes.put(data.name, clazz)
    }

    return classes
}

private const val PATH = "character"

fun Routing.characterService(db: Database, httpClient: HttpClient) {
    post("character/postCharacter") {
        withUserInfo { userInfo ->
            val response = call.receiveText()
            val character = gson.fromJson(response, Characters::class.java)
            val charId = if (character.id <= 0) {
                val maxId = db.characterQueries.selectHighestIdForOwner(userInfo.id).executeAsOne().max ?: 0
                maxId + 1
            } else {
                character.id
            }

            db.characterQueries.insertOrReplace(character.copy(characterOwner = userInfo.id, id = charId))
            call.respondText(charId.toString())
        }
    }

    post("character/setHp") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterQueries.setHp(body.getLong("hp"), body.getLong("id"), userInfo.id)
            call.respond(body.getLong("id").toString())
        }
    }


    delete("character/deleteCharacter/{id}") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            call.parameters["id"]?.let { db.characterQueries.delete(id = it.toLong(), owner = userInfo.id) }
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("character/resetClassSpells") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            db.characterClassSpellCrossRefQueries.deleteByCharacterId(
                characterId = call.parameters["characterId"]!!.toLong(),
                classId = call.parameters["classId"]!!.toLong(),
                owner = userInfo.id
            )
            call.respond(HttpStatusCode.OK, "Reset")
        }
    }

    delete("character/deleteClass") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            db.characterClassCrossRefQueries.delete(
                characterId = call.parameters["characterId"]!!.toLong(),
                classId = call.parameters["classId"]!!.toLong(),
                owner = userInfo.id
            )

            db.classChoiceEntityQueries.delete(
                characterId = call.parameters["characterId"]!!.toLong(),
                classId = call.parameters["classId"]!!.toLong(),
                owner = userInfo.id
            )

            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    get("character/raceChoiceData") {
        withUserInfo {
            val value = db.raceChoiceEntityQueries.select(
                characterId = call.parameters["characterId"]!!.toLong(),
                owner = it.id
            ).executeAsOneOrNull()
            call.respondText(gson.toJson(value).clean())
        }
    }

    get("character/characterClasses") {
        withUserInfo {
            val value = db.characterQueries.selectClasses(
                characterId = call.parameters["characterId"]!!.toLong(),
                owner = it.id
            )
            call.respondText(serializeCharacterClasses(value).toString())
        }
    }

    webSocket("character/characterClassesLive") {
        sendCollectedDatabaseConnection(
            query = { it, id ->  db.characterClassCrossRefQueries.selectCharacterClasses(it.id, id) },
            executionStrategy = { executeAsList() },
        )
    }

    get("character/characterClassNameLevel") {
        withUserInfo {
            val value = db.characterQueries.selectClassNameLevelForCharacter(
                id = call.parameters["id"]!!.toLong(),
                owner = it.id
            ).executeAsList()
            call.respondText(gson.toJson(value))
        }
    }


    get("character/subraceChoiceData") {
        withUserInfo {
            val value = db.subraceChoiceEntityQueries.select(
                characterId = call.parameters["characterId"]!!.toLong(),
                owner = it.id
            ).executeAsOneOrNull()
            call.respondText(gson.toJson(value).clean())
        }
    }

    get("character/numberOfPreparedSpells") {
        withUserInfo {
            val value = db.characterClassSpellCrossRefQueries.getNumPreped(
                characterId = call.parameters["characterId"]!!.toLong(),
                owner = it.id,
                classId = call.parameters["classId"]!!.toLong()
            ).executeAsOne()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/classFeatures") {
        withUserInfo {
            val value = db.classesQueries.getFeatures(
                owner = it.id,
                classId = call.parameters["classId"]!!.toLong(),
                maxLevel = call.parameters["maxLevel"]!!.toLong()
            ).executeAsList()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/pactMagicSpells") {
        withUserInfo {
            val value = db.characterQueries.selectPactMagicSpells(
                owner = it.id,
                classId = call.parameters["classId"]!!.toLong(),
                characterId = call.parameters["characterId"]!!.toLong(),
            ).executeAsOne()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/pactSlots") {
        withUserInfo {
            val value = db.characterQueries.selectPactSlots(
                owner = it.id,
                classId = call.parameters["classId"]!!.toLong(),
                characterId = call.parameters["characterId"]!!.toLong(),
            ).executeAsOne()
            call.respondText(value.toString())
        }
    }

    get("character/featureChoiceChosen") {
        withUserInfo {
            val value = db.characterQueries.selectFeatureChoiceChosen(
                owner = it.id,
                choiceId = call.parameters["choiceId"]!!.toLong(),
                characterId = call.parameters["characterId"]!!.toLong(),
                index = call.parameters["index"]!!.toLongOrNull(),
            ).executeAsList().map { it.index_ to it }
            call.respondText(gson.toJson(value))
        }
    }

    get("character/isFeatureActive") {
        withUserInfo {
            val value = db.characterQueries.isFeatureActive(
                owner = it.id,
                featureId = call.parameters["featureId"]!!.toLong(),
                characterId = call.parameters["characterId"]!!.toLong(),
                featureIndex = call.parameters["featureIndex"]!!.toLong(),
            ).executeAsOneOrNull()

            if(value == true) {
                call.respondText("1")
            } else {
                call.respondText("0")
            }
        }
    }

    get("$PATH/infusionIndex") {
        withUserInfo {
            val value = db.characterQueries.selectInfusionIndex(
                owner = it.id,
                characterId = call.parameters["characterId"]!!.toLong(),
                featureId = call.parameters["featureId"]!!.toLong(),
            ).executeAsOneOrNull() ?: 0
            call.respondText(value.toString())
        }
    }

    get("character/backpack") {
        withUserInfo {
            val value = db.characterQueries.selectBackpack(
                owner = it.id,
                id = call.parameters["id"]!!.toLong(),
            ).executeAsOne()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/featChoiceChosen") {
        withUserInfo {
            val value = db.characterQueries.selectChosenFeats(
                owner = it.id,
                characterId = call.parameters["characterId"]!!.toLong(),
                choiceId = call.parameters["choiceId"]!!.toLong(),
            ).executeAsList()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/classFeats") {
        withUserInfo {
            val value = db.characterQueries.selectClassFeats(
                owner = it.id,
                characterId = call.parameters["characterId"]!!.toLong(),
                classId = call.parameters["classId"]!!.toLong(),
            ).executeAsList()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/spellCastingForClass") {
        withUserInfo { info ->
            val spells = db.characterQueries.selectSpellCastingForClass(
                owner = info.id,
                characterId = call.parameters["characterId"]!!.toLong(),
                classId = call.parameters["classId"]!!.toLong(),
            ).executeAsList()
            val response = JSONArray()
            spells.forEach {
                val spell = JSONObject(gson.toJson(it))
                spell.remove("isPrepared")
                response.put(spell)
                response.put(
                    when (it.isPrepared) {
                        1L -> true
                        0L -> false
                        else -> null
                    }
                )
            }

            call.respondText(response.toString(0))
        }
    }

    get("character/spellCastingForSubclass") {
        withUserInfo {
            val value = db.characterQueries.selectSpellCastingForSubclass(
                owner = it.id,
                characterId = call.parameters["characterId"]!!.toLong(),
                subclassId = call.parameters["subclassId"]!!.toLong(),
            ).executeAsOne()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/classChoice") {
        withUserInfo {
            val value = db.classChoiceEntityQueries.select(
                owner = it.id,
                characterId = call.parameters["characterId"]!!.toLong(),
                classId = call.parameters["classId"]!!.toLong(),
            ).executeAsOne()
            call.respondText(gson.toJson(value))
        }
    }

    get("character/backgroundChoice") {
        withUserInfo {
            val value = db.backgroundChoiceEntityQueries.select(
                owner = it.id,
                id = call.parameters["characterId"]!!.toLong(),
            ).executeAsOneOrNull()
            call.respondText(gson.toJson(value))
        }
    }


    //Due to constraints of sqldelight this runs several queries which is quite inefficient update this should it become possible.
    get("character/allSpellsByList") {
        withUserInfo {
            val lists: List<Long> = gson.fromJson(call.parameters["classIds"], object : TypeToken<List<Long>>() {}.type)
            val response = JSONArray()
            lists.forEach { list ->
                val spells = db.characterQueries.selectAllSpellsByList(
                    owner = it.id,
                    list = list,
                    id = call.parameters["id"]!!.toLong(),
                ).executeAsList()
                spells.forEach {
                    response.put(JSONObject(gson.toJson(it)))
                    response.put(if (it.isPrepared == 1L) true else false)
                }
            }

            call.respondText(response.toString())
        }
    }

    get("character/unfilledCharacter") {
        withUserInfo {
            val value = db.characterViewQueries.getById(id = call.parameters["characterId"]!!.toLong(), owner = it.id)
            call.respondText(serializeUnfilledCharacter(value.executeAsOne()).toString())
        }
    }


    webSocket("character/getLiveCharacters") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            db.characterViewQueries.selectLimitedFor(userInfo.id).asFlow().collect { x ->
                // Modified code from unfilled character serializer to allow for fetching less data.
                // Used to prevent unnecessary querying and sending of data as the UI does not currently display any of the
                // data that the default serializer requires.
                val characters = x.executeAsList().map { sqlResponse ->
                    val character = JSONObject()

                    //Add character data.
                    character.put("id", sqlResponse.id)
                    character.put("name", sqlResponse.name)

                    //Add Race data
                    val raceName = sqlResponse.raceName
                    if (raceName != null) {
                        val race = JSONObject()
                        race.apply {
                            put("raceName", raceName)
                        }
                        character.put("race", race)
                    }

                    val backgroundName = sqlResponse.backgroundname
                    if (backgroundName != null) {
                        //Add background data
                        val background = JSONObject()
                        background.apply {
                            put("name", backgroundName)
                        }
                        character.put("background", background)
                    }
                    character
                }

                send(Frame.Text(characters.toString()))
            }
        }
    }

    webSocket("character/getLiveCharacter") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            for (frame in incoming) {
                frame as? Frame.Text ?: continue
                val receivedText = frame.readText()
                try {
                    db.characterViewQueries.getById(id = receivedText.toLong(), owner = userInfo.id).asFlow().collect {
                        val character = serializeUnfilledCharacter(it.executeAsOne())

                        //Send the converted json.
                        send(Frame.Text(gson.toJson(character.toMap()).clean()))
                    }

                } catch (e: NumberFormatException) {
                    send(Frame.Text("Invalid Id"))
                }
            }
        }
    }

    post("character/addBackground") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterBackgroundCrossRefQueries.insert(
                characterId = body.getLong("characterId"),
                backgroundId = body.getLong("backgroundId"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/insertBackgroundChoice") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.backgroundChoiceEntityQueries.insert(
                BackgroundChoiceEntity = BackgroundChoiceEntity(
                    characterId = body.getLong("characterId"),
                    backgroundId = body.getLong("backgroundId"),
                    languageChoices = jsonListAdapter.decode(body.getString("languageChoices")),
                    owner = userInfo.id
                )
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/addClassFeat") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.classFeatCrossRefQueries.insert(
                characterId = body.getLong("characterId"),
                classId = body.getLong("classId"),
                featId = body.getLong("featId"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/addSubclassSpell") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.subclassSpellCastingSpellCrossRefQueries.insert(
                spellId = body.getLong("spellId"),
                characterId = body.getLong("characterId"),
                subclassId = body.getLong("subclassId"),
                owner = userInfo.id,
                isPrepared = try {
                    body.getLong("isPrepared")
                } catch (e: Exception) {
                    null
                }
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/addClassSpell") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterClassSpellCrossRefQueries.insert(
                spellId = body.getLong("spellId"),
                characterId = body.getLong("characterId"),
                classId = body.getLong("classId"),
                owner = userInfo.id,
                isPrepared = try {
                    if (body.getBoolean("isPrepared")) 1 else 0
                } catch (e: Exception) {
                    null
                }
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/insertFeatureChoice") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.featureChoiceChoiceEntityQueries.insert(
                featureId = body.getLong("featureId"),
                characterId = body.getLong("characterId"),
                choiceId = body.getLong("choiceId"),
                index = body.getLong("index"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }


    post("character/updateBackpack") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateBackPack(
                jsonObjectAdapter.decode(body.getString("backpack")),
                body.getLong("id"),
                userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/addSubclass") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterSubclassCrossRefQueries.insert(
                subClassId = body.getLong("subclassId"),
                characterId = body.getLong("characterId"),
                classId = body.getLong("classId"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/insertPactMagicState") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.pactMagicStateEntityQueries.insertOrReplace(
                characterId = body.getLong("characterId"),
                classId = body.getLong("classId"),
                slotsCurrentAmount = body.getLong("slotsCurrentAmount"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }


    post("character/updateDeathSaveSuccesses") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateDeathSaveSuccesses(
                body.getLong("successes"),
                body.getLong("id"),
                userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/updateDeathSaveFailures") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateDeathSaveFailures(
                body.getLong("failures"),
                body.getLong("id"),
                userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/insertSpellSlots") {
        withUserInfo { userInfo: UserInfo ->
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateSpellSlots(
                spellSlots = jsonListAdapter.decode(body.getJSONArray("spellSlots").toString()),
                id = body.getLong("id"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("character/changeName") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateName(
                name = body.getString("name"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/changeBonds") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateBonds(
                bonds = body.getString("it"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/changePersonalityTraits") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updatePersonalityTraits(
                personalityTraits = body.getString("it"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/changeNotes") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateNotes(
                notes = body.getString("it"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/changeFlaws") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateFlaws(
                flaws = body.getString("it"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/changeIdeals") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateIdeals(
                ideals = body.getString("it"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }


    post("$PATH/heal") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.heal(
                hp = body.getLong("hp"),
                maxHp = body.getLong("maxHp"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/damage") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            val dmg = body.getLong("damage")
            val id = body.getLong("id")
            val temp = db.characterQueries.selectTempHp(
                id = id,
                owner = it.id
            ).executeAsOneOrNull() ?: 0

            if(temp > 0) {
                db.characterQueries.updateTempHp(id = id, hp = maxOf(0, temp - dmg), owner = it.id)
            }


            // This causes healing in some cases solve!!!
            db.characterQueries.damage(
                hp = maxOf(0, dmg - temp),
                id = id,
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/setTemp") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterQueries.updateTempHp(
                hp = body.getLong("temp"),
                id = body.getLong("id"),
                owner = it.id
            )
            call.respond(status = HttpStatusCode.OK, "Updated")
        }
    }

    post("$PATH/addClass") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterClassCrossRefQueries.insert(
                CharacterClassCrossRef(
                    characterId = body.getLong("characterId"),
                    classId = body.getLong("classId"),
                    owner = it.id
                )
            )
            call.respond(body.getLong("characterId").toString())
        }
    }

    post("$PATH/removeClass") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterClassCrossRefQueries.delete(
                characterId = body.getLong("characterId"),
                classId = body.getLong("classId"),
                owner = it.id
            )
        }
    }

    post("$PATH/addClassChoice") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.classChoiceEntityQueries.insertClassChoiceEntity(
                characterId = body.getLong("characterId"),
                classId = body.getLong("classId"),
                owner = it.id,
                level = body.getLong("level"),
                isBaseClass = body.getBoolean("isBaseClass"),
                totalNumOnGoldDie = body.getLong("totalNumOnGoldDie"),
                abilityImprovementsGranted = jsonListAdapter.decode((body.getString("abilityImprovementsGranted"))),
                tookGold = body.getBoolean("tookGold"),
                proficiencyChoicesByString = jsonListAdapter.decode(body.getString("proficiencyChoicesByString"))
            )
            call.respond(body.getLong("classId").toString())
        }
    }

    post("$PATH/addRace") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterRaceCrossRefQueries.insert(
                id = body.getLong("characterId"),
                raceId = body.getLong("raceId"),
                owner = it.id
            )
            call.respond(HttpStatusCode.OK)
        }
    }

    post("$PATH/addSubrace") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterSubraceCrossRefQueries.insert(
                characterId = body.getLong("characterId"),
                subraceId = body.getLong("subraceId"),
                owner = it.id
            )
        }
    }

    post("$PATH/addSubraceChoice") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.subraceChoiceEntityQueries.insert(
                characterId = body.getLong("characterId"),
                subraceId = body.getLong("subraceId"),
                owner = it.id,
                abcchosenByString = jsonListAdapter.decode(body.getString("abilityBonusChoice")),
                languageChoice = jsonListAdapter.decode(body.getString("languageChoice")),
                abilityBonusOverrides = jsonListAdapter.decode(body.getString("abilityBonusOverrides"))
            )
        }
    }

    post("$PATH/addRaceChoice") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.raceChoiceEntityQueries.insert(
                characterId = body.getLong("id"),
                raceId = body.getLong("raceId"),
                owner = it.id,
                abcchosenByString = body.getString("abilityBonusChoice"),
                languageChoice = jsonListAdapter.decode(body.getString("languageChoice")),
                abilityBonusOverrides = jsonListAdapter.decode(body.getString("abilityBonusOverrides")),
                proficiencyChoice = jsonListAdapter.decode(body.getString("proficiencyChoice"))
            )
        }
    }

    post("$PATH/insertCharacterFeatureState") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.characterFeatureStateQueries.insert(
                characterId = body.getLong("characterId"),
                featureId = body.getLong("featureId"),
                featureIndex = body.getLong("featureIndex"),
                owner = it.id,
                isActive = body.getBoolean("isActive")
            )
            call.respond(HttpStatusCode.OK, "")
        }
    }


    post("$PATH/insertFeatChoiceChoice") {
        withUserInfo {
            val body = JSONObject(call.receiveText())
            db.featChoiceChoiceEntityQueries.insert(
                characterId = body.getLong("characterId"),
                choiceId = body.getLong("choiceId"),
                featId = body.getLong("featId"),
                owner = it.id
            )
            call.respond(HttpStatusCode.OK, "")
        }
    }


    get("$PATH/featFeaturesWithoutOptions") {
        withUserInfo {
            val features = db.featFeatureCrossRefQueries.selectFeaturesForFeat(
                owner = it.id,
                featId = call.parameters["featId"]!!.toLong()
            ).executeAsList()


            call.respond(
                db.fillOutFeatureList(
                    features = features,
                    owner = it.id,
                    fillChosen = true,
                    fillOptions = false,
                    characterId = call.parameters["characterId"]!!.toLong()
                ).toString()
            )
        }
    }
}
