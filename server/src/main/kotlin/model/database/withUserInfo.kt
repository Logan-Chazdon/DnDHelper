package gmail.loganchazdon.dndhelper.model.database

import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

suspend fun RoutingContext.withUserInfo(
    autoRespond : Boolean= true,
    block: suspend RoutingContext.(userInfo: UserInfo) -> Unit
) {
    getSession(call)?.let { session ->
        val userInfo = getUserInfo(applicationHttpClient, session, call)
        block(userInfo)
        if(autoRespond) call.respond(HttpStatusCode.OK)
    }
}