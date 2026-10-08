package gmail.loganchazdon.dndhelper.model.services

import gmail.loganchazdon.database.Database
import gmail.loganchazdon.dndhelper.model.database.withUserInfo
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import java.time.LocalDateTime

fun Routing.accountService(db: Database) {
    post("/deleteAccount") {
        withUserInfo { userInfo ->
            // Store the deletion event.
            db.accountDeletionsQueries.insertEvent(LocalDateTime.now().toString())

            // Delete the users account.
            db.usersQueries.deleteUser(userInfo.id)


            // Log the user out.
            call.sessions.clear("USER_SESSION")
        }
    }

    post("/logout") {
        call.sessions.clear("USER_SESSION")
        call.respond(HttpStatusCode.OK)
    }
}