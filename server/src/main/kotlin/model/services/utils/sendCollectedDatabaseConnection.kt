package gmail.loganchazdon.dndhelper.model.services.utils

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import gmail.loganchazdon.dndhelper.model.database.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*

/**Creates and collects a flow using query. Executes and serializes the results before sending them over the websocket connection. */
public suspend fun <T : Any, R : Any> DefaultWebSocketServerSession.sendCollectedDatabaseConnection(
    query: (userInfo: UserInfo) -> Query<T>,
    executionStrategy: Query<T>.() -> R,
    serializer: (R) -> String = { gsonInstance.toJson(it) },
) {
    getSession(call)?.let { userSession ->
        val userInfo = getUserInfo(
            httpClient = applicationHttpClient,
            userSession = userSession,
            call = call
        )

        query(userInfo).asFlow().collect { query ->
            val data = executionStrategy(query)
            send(serializer(data))
        }
    }
}

// Overloaded function for websockets that need to wait for an id.
public suspend fun <T : Any, R : Any> DefaultWebSocketServerSession.sendCollectedDatabaseConnection(
    query: (userInfo: UserInfo, id: Long) -> Query<T>,
    executionStrategy: Query<T>.() -> R,
    serializer: (R) -> String = { gsonInstance.toJson(it) },
) {
    getSession(call)?.let { userSession ->
        val userInfo = getUserInfo(
            httpClient = applicationHttpClient,
            userSession = userSession,
            call = call
        )
        for (frame in incoming) {
            frame as Frame.Text
            val id = frame.readText().toLong()

            query(userInfo, id).asFlow().collect { query ->
                val data = executionStrategy(query)
                send(serializer(data))
            }
        }
    }
}