package services

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.ktor.client.plugins.cookies.*
import io.ktor.http.*
import kotlinx.coroutines.flow.first


/**
 * This only stores our user session for access to the backend.
 * */
class PreferenceCookiesStorage(private val dataStore: DataStore<Preferences>) : CookiesStorage {
    private val key = stringPreferencesKey("USER_SESSION")

    override suspend fun addCookie(requestUrl: Url, cookie: Cookie) {
        dataStore.edit { data ->
            data[key] = cookie.value
        }
    }

    override fun close() {

    }

    override suspend fun get(requestUrl: Url): List<Cookie> {
        val cookie = dataStore.data.first()[key]
        return listOf(
            Cookie(name = "USER_SESSION", value = cookie ?: "")
        )
    }
}