package converters

import kotlinx.serialization.json.*
import model.*

object UnfilledCharacterSerializer {
    fun deserialize(input: String, format: Json): Character {
        val json = format.parseToJsonElement(input).jsonObject
        fun getString(key: String): String {
            return json[key]?.jsonPrimitive?.content ?: ""
        }

        fun getInt(key: String): Int {
            return json[key]?.jsonPrimitive?.int ?: 0
        }

        fun getBool(key: String): Boolean {
            return json[key]?.jsonPrimitive?.boolean ?: false
        }

        fun getStringList(key: String): MutableList<String> {
            return (json[key]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()).toMutableList()
        }

        fun getArray(key: String): JsonArray? {
            return json[key]?.jsonArray
        }

        fun getProfs(key: String): MutableList<Proficiency> {
            return getArray(key)?.map { format.decodeFromJsonElement<Proficiency>(it) }?.toMutableList()
                ?: mutableListOf()
        }

        fun getLangs(key: String): MutableList<Language> {
            return getArray(key)?.map { format.decodeFromJsonElement<Language>(it) }?.toMutableList()
                ?: mutableListOf()
        }

        fun getSlots(key: String): MutableList<Resource> {
            return getArray(key)?.map { format.decodeFromJsonElement<Resource>(it) }?.toMutableList()
                ?: mutableListOf()
        }

        fun getJsonObject(key: String) : String? {
            return json.getOrElse(
                key,
                defaultValue = { return null }
            ).jsonObject.toString()
        }

        try {
            return Character(
                name = getString("name"),
                personalityTraits = getString("personalityTraits"),
                ideals = getString("ideals"),
                bonds = getString("bonds"),
                flaws = getString("flaws"),
                notes = getString("notes"),
                currentHp = getInt("currentHp"),
                tempHp = getInt("tempHp"),
                conditions = getStringList("conditions"),
                resistances = getStringList("resistances"),
                id = getInt("id"),
                statGenerationMethodIndex = getInt("statGenerationMethodIndex"),
                baseStats = getJsonObject("baseStats")?.let { format.decodeFromString(it) } ?: mutableMapOf(),
                backpack = getJsonObject("backpack")?.let { format.decodeFromString(it) } ?: Backpack(),
                inspiration = getBool("inspiration"),
                positiveDeathSaves = getInt("positiveDeathSaves"),
                negativeDeathSaves = getInt("negativeDeathSaves"),
                spellSlots = getSlots("spellSlots"),
                addedLanguages = getLangs("addedLanguages"),
                addedProficiencies = getProfs("addedProficiencies")
            ).apply {
                race =  if(json.keys.contains("race")) {
                    format.decodeFromString(getJsonObject("race")!!)
                } else null

                background = if(json.keys.contains("background"))
                    format.decodeFromString(getJsonObject("background")!!)
                else null
            }
        }catch(e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

}