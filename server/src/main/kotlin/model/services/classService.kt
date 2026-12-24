package gmail.loganchazdon.dndhelper.model.services

import app.cash.sqldelight.coroutines.asFlow
import gmail.loganchazdon.database.Classes
import gmail.loganchazdon.database.Database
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
import org.json.JSONObject

fun Routing.classService(db: Database, httpClient: HttpClient) {
    get("class/getAllClasses") {
        withUserInfo { userInfo ->
            call.respond(
                gson.toJson(
                    db.classesQueries.selectNameIdHitDieFromClassesByOwner(userInfo.id).executeAsList()
                )
            )
        }
    }

    webSocket("class/homebrewClasses") {
        sendCollectedDatabaseConnection(
            query = { db.classesQueries.getHomebrewClasses(it.id) },
            executionStrategy = { executeAsList() },
        )
    }

    webSocket("class/getClassFeatures") {
        sendCollectedDatabaseConnection(
            query = { userData, id -> db.classesQueries.selectNameIdFromFeaturesByClass(id, userData.id) },
            executionStrategy = { executeAsList() },
        )
    }

    get("class/getUnfilledClass/{id}") {
        withUserInfo { userInfo: UserInfo ->
            try {
                val id = call.parameters["id"]!!.toLong()
                val query = db.classesQueries.getClassById(id = id, owner = userInfo.id).executeAsOne()
                call.respondText(
                    gson.toJson(
                        query
                    ).clean()
                )
            } catch (e: Exception) {
                call.respond(HttpStatusCode(400, "Invalid Id"))
            }
        }
    }


    get("class/getClassIdsByName") {
        withUserInfo { userInfo ->
            call.respondText(
                gson.toJson(
                    db.classesQueries.getClassIdsByName(
                        call.parameters["name"]!!,
                        userInfo.id
                    ).executeAsList()
                )
            )
        }
    }

    get("class/classSpells") {
        withUserInfo { userInfo ->
            call.respondText(
                gson.toJson(
                    db.classSpellCrossRefQueries.selectSpellsByClass(
                        classId = call.parameters["classId"]!!.toLong(),
                        owner = userInfo.id
                    ).executeAsList()
                )
            )
        }
    }

    get("class/getFilledLevelPath") {
        withUserInfo { userInfo ->
            val data = db.classesQueries.selectLevelPath(
                call.parameters["classId"]!!.toLong(),
                userInfo.id
            ).executeAsList()
            val response = db.fillOutFeatureList(data, userInfo.id).toString()

            call.respondText(response)
        }
    }

    get("class/getNamesAndIds") {
        withUserInfo { userInfo ->
            call.respondText(
                gson.toJson(
                    db.classesQueries.selectIdNameFor(
                        userInfo.id
                    ).executeAsList()
                )
            )
        }
    }

    webSocket("class/getSubclassClasses") {
        getSession(call)?.let { session ->
            val userInfo = getUserInfo(httpClient, session, call)

            for (frame in incoming) {
                frame as Frame.Text
                val id = frame.readText().toLong()

                db.classesQueries.selectNameAndIdBySubclass(
                    userInfo.id,
                    id
                ).asFlow().collect {
                    send(
                        gson.toJson(it.executeAsList())
                    )
                }
            }
        }
    }




    post("class/insertClass") {
        withUserInfo { userInfo ->
            val response = call.receiveText()
            val clazz = gson.fromJson(response, Classes::class.java)
            val newId = if (clazz.id <= 0) {
                (db.classesQueries.selectHighestIdForOwner(userInfo.id).executeAsOne().max ?: 0).orMinimum() + 1
            } else {
                clazz.id
            }
            db.classesQueries.insertClass(clazz.copy(owner = userInfo.id, id = newId))
            call.respondText(newId.toString(), status = HttpStatusCode.OK)
        }
    }

    post("class/insertClassFeature") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())

            db.classFeatureCrossRefQueries.insert(
                featureId = body.getLong("featureId"),
                id = body.getLong("id"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Inserted")
        }
    }

    post("class/insertClassSubclass") {
        withUserInfo { userInfo ->
            val body = JSONObject(call.receiveText())

            db.classSubclassCrossRefQueries.insert(
                subclassId = body.getLong("subclassId"),
                classId = body.getLong("classId"),
                owner = userInfo.id
            )
            call.respond(status = HttpStatusCode.OK, "Inserted")
        }
    }




    delete("class/deleteClassFeature") {
        withUserInfo { userInfo ->
            db.classFeatureCrossRefQueries.delete(
                owner = userInfo.id,
                classId = call.parameters["id"]!!.toLong(),
                featureId = call.parameters["featureId"]!!.toLong()
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("class/deleteClassSubclass") {
        withUserInfo { userInfo ->
            db.classSubclassCrossRefQueries.deleteBy(
                owner = userInfo.id,
                classId = call.parameters["classId"]!!.toLong(),
                subclassId = call.parameters["subclassId"]!!.toLong()
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }

    delete("class/deleteClass") {
        withUserInfo { userInfo ->
            db.classesQueries.deleteClass(
                owner = userInfo.id,
                id = call.parameters["id"]!!.toLong(),
            )
            call.respond(HttpStatusCode.OK, "Item deleted")
        }
    }
}
