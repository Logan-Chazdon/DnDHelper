package gmail.loganchazdon.dndhelper.model.services

import app.cash.sqldelight.coroutines.asFlow
import gmail.loganchazdon.database.Database
import gmail.loganchazdon.database.FeatureChoiceEntity
import gmail.loganchazdon.database.Features
import gmail.loganchazdon.dndhelper.model.database.*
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

fun Routing.featureService(db: Database, httpClient: HttpClient) {
    webSocket("feature/liveFeature") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            for (frame in incoming) {
                frame as? Frame.Text ?: continue
                val receivedText = frame.readText()
                try {
                    db.featuresQueries.selectAll(receivedText.toLong(), owner = userInfo.id).asFlow().collect {
                        val feature = gson.toJson(it.executeAsOne())

                        //Send the converted json.
                        send(Frame.Text(feature.toString().clean()))
                    }

                } catch (e: NumberFormatException) {
                    send(Frame.Text("Invalid Id"))
                }
            }
        }
    }

    webSocket("feature/liveFeatureChoices") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            for (frame in incoming) {
                frame as? Frame.Text ?: continue
                val receivedText = frame.readText()
                try {
                    db.featureChoiceEntityQueries.selectAllFor(
                        featureId = receivedText.toLong(),
                        owner = userInfo.id
                    ).asFlow().collect {
                        val feature = gson.toJson(it.executeAsList())

                        //Send the converted json.
                        send(Frame.Text(feature.toString().clean()))
                    }

                } catch (e: NumberFormatException) {
                    send(Frame.Text("Invalid Id"))
                }
            }
        }
    }

    webSocket("feature/liveFeatureSpells") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            for (frame in incoming) {
                frame as? Frame.Text ?: continue
                val receivedText = frame.readText()
                try {
                    db.featureSpellCrossRefQueries.selectSpellsForFeature(
                        featureId = receivedText.toLong(),
                        owner = userInfo.id
                    ).asFlow().collect {
                        val feature = gson.toJson(it.executeAsList())

                        //Send the converted json.
                        send(Frame.Text(feature.toString().clean()))
                    }

                } catch (e: NumberFormatException) {
                    send(Frame.Text("Invalid Id"))
                }
            }
        }
    }

    webSocket("feature/liveAllIndexes") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)
            db.indexRefQueries.selectAll(
                owner = userInfo.id
            ).asFlow().collect {
                val spells = gson.toJson(it.executeAsList())

                //Send the converted json.
                send(Frame.Text(spells.toString().clean()))
            }
        }
    }




    post("feature/insertFeature") {
        withUserInfo { userInfo ->
            val response = call.receiveText()
            val feature = gson.fromJson(response, Features::class.java)
            val newId = if (feature.featureId <= 0) {
                (db.featuresQueries.selectHighestIdForOwner(userInfo.id).executeAsOne().max ?: 0).orMinimum() + 1
            } else {
                feature.featureId
            }
            db.featuresQueries.insert(feature.copy(owner = userInfo.id, featureId = newId))
            call.respondText(newId.toString())
        }
    }

    post("feature/insertFeatureSpell") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.featureSpellCrossRefQueries.insert(
                featureId = body.getLong("featureId"),
                spellId = body.getLong("spellId"),
                owner = userInfo.id
            )
            call.respond(HttpStatusCode.OK, "Inserted")
        }
    }

    post("feature/insertFeatureOptions") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.featureOptionsCrossRefQueries.insert(
                featureId = body.getLong("featureId"),
                id = body.getLong("id"),
                owner = userInfo.id
            )
            call.respond(HttpStatusCode.OK, "Inserted")
        }
    }

    post("feature/insertFeatureChoice") {
        // This needs to generate an id if it does not get one that is greater than 0
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText()).put("owner", userInfo.id)

            // If the id is below 1 generate a new id.
            if(body.getLong("id") < 1) {
                val newID = (db.featureChoiceEntityQueries.selectHighestIdForOwner(userInfo.id).executeAsOne().max  ?: 0).orMinimum() + 1
                body.put("id",newID)
            }

            db.featureChoiceEntityQueries.insert(
                gson.fromJson(body.toString(), FeatureChoiceEntity::class.java)
            )
            call.respondText(body.getLong("id").toString())
        }
    }

    post("feature/insertIndex") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.indexRefQueries.insert(
                owner = userInfo.id,
                index = body.getString("index"),
                ids = body.getJSONArray("ids").toString()
            )
            call.respondText(body.getString("index").toString())
        }
    }

    post("feature/insertOptionsFeature") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.optionsFeatureCrossRefQueries.insertOptionsFeatureCrossRef(
                owner = userInfo.id,
                featureId = body.getLong("featureId"),
                choiceId = body.getLong("choiceId"),
            )
            call.respondText(body.getLong("featureId").toString())
        }
    }

    post("feature/insertFeatureChoiceIndex") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            db.featureChoiceIndexCrossRefQueries.insert(
                owner = userInfo.id,
                choiceId = body.getLong("choiceId"),
                index = body.getString("index"),
                levels = body.optString("levels", null),
                classes = body.optString("classes", null),
                schools = body.optString("schools", null),
            )
            call.respondText(body.getLong("choiceId").toString())
        }
    }

    post("feature/removeIdFromRef") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())
            //Fetch the old version from the database.
            val oldRef = db.indexRefQueries.select(
                index = body.getString("ref"),
                owner = userInfo.id
            ).executeAsOne()

            //Remove the requested id.
            val refJson = JSONArray(oldRef.ids)
            refJson.removeAll { it == body.getInt("id") }

            //Update the database with the new version.
            db.indexRefQueries.insert(
                index = body.getString("ref"),
                ids = refJson.toString(),
                owner = userInfo.id
            )

            //Respond to the call.
            call.respondText("removed")
        }
    }



    get("feature/featureChoices") {
        withUserInfo { userInfo: UserInfo ->
            val value = db.featureChoiceEntityQueries.selectAllFor(
                owner = userInfo.id,
                featureId = call.parameters["featureId"]!!.toLong()
            ).executeAsList()
            call.respond(gson.toJson(value))
        }
    }

    get("feature/featureSpells") {
        withUserInfo { userInfo: UserInfo ->
            val value = db.featureSpellCrossRefQueries.selectSpellsForFeature(
                owner = userInfo.id,
                featureId = call.parameters["featureId"]!!.toLong()
            ).executeAsList()
            call.respond(gson.toJson(value))
        }
    }

    get("feature/getFeatureIdFromSpell") {
        withUserInfo { userInfo: UserInfo ->
            val value = db.featureSpellCrossRefQueries.selectFeatureForSpell(
                owner = userInfo.id,
                id = call.parameters["id"]!!.toLong()
            ).executeAsList()
            call.respond(gson.toJson(value.getOrElse(0) { 0 }))
        }
    }

    get("feature/featureChoiceOptions") {
        //TODO test this thoroughly and reread the sql.
        withUserInfo { userInfo: UserInfo ->
            val value = db.featuresQueries.selectFeatureOptions(
                owner = userInfo.id,
                featureChoiceId = call.parameters["featureChoiceId"]!!.toLong()
            ).executeAsList()
            call.respond(gson.toJson(value))
        }
    }

    webSocket("feature/featureChoiceOptionsLive") {
        sendCollectedDatabaseConnection(
            query = { userInfo, id ->
                db.featuresQueries.selectFeatureOptions(
                    owner = userInfo.id,
                    featureChoiceId = id
                )
            },
            executionStrategy = { executeAsList() },
            // Custom serializer to convert full features into NameAndIdPojo.
            serializer = { list ->
                val jsonList = JSONArray()
                list.forEach {
                    val obj = JSONObject()
                    obj.put("name", it.name)
                    obj.put("id", it.featureId)
                    jsonList.put(obj)
                }
                jsonList.toString()
            }
        )
    }



    delete("feature/clearFeatureChoiceIndexRefs") {
        withUserInfo { userInfo ->
            db.featureChoiceIndexCrossRefQueries.clearForId(
                id = call.parameters["id"]!!.toLong(),
                owner = userInfo.id
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("feature/deleteFeatureFeatureChoice") {
        withUserInfo { userInfo ->
            db.featureChoiceChoiceEntityQueries.delete(
                characterId = call.parameters["characterId"]!!.toLong(),
                choiceId = call.parameters["choiceId"]!!.toLong(),
                owner = userInfo.id
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("feature/deleteFeatureOptions") {
        withUserInfo { userInfo ->
            db.featureOptionsCrossRefQueries.delete(
                id = call.parameters["id"]!!.toLong(),
                owner = userInfo.id,
                featureId = call.parameters["featureId"]!!.toLong()
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("feature/deleteOptionsFeature") {
        withUserInfo { userInfo ->
            db.optionsFeatureCrossRefQueries.insertOptionsFeatureCrossRef(
                choiceId = call.parameters["choiceId"]!!.toLong(),
                owner = userInfo.id,
                featureId = call.parameters["featureId"]!!.toLong()
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("feature/removeFeatureSpell") {
        withUserInfo { userInfo ->
            db.featureSpellCrossRefQueries.delete(
                spellId = call.parameters["spellId"]!!.toLong(),
                featureId = call.parameters["featureId"]!!.toLong(),
                owner = userInfo.id
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }
}