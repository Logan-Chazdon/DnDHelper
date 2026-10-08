package services

import io.ktor.client.*

class AccountService(client: HttpClient) : Service(client = client) {
    enum class Paths(val path: String) {
        Logout("/logout"),
        DeleteAccount("/deleteAccount")
    }

    suspend fun logOut() {
        postTo(
            path = Paths.Logout.path,
            json = {}
        )
    }

    suspend fun deleteAccount() {
        postTo(
            path = Paths.DeleteAccount.path,
            json = {}
        )
    }
}