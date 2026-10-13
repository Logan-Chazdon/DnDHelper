package gmail.loganchazdon.dndhelper.model.database

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.apache.v2.ApacheHttpTransport
import com.google.api.client.json.gson.GsonFactory

// Handles caching of use access tokens and JWTS.


// Verifier for JWT tokens.
private val verifier = GoogleIdTokenVerifier.Builder(
    ApacheHttpTransport(),
    GsonFactory()
).setAudience(
    listOf(
        System.getenv("clientId") + ".apps.googleusercontent.com",
        System.getenv("webClientId") + ".apps.googleusercontent.com"
    )
)
    .build()


/**In memory cache of JWTs.
 *
 * Key: AccessToken,
 * Value: JWT
 **/
val tokenCache = mutableMapOf<String, String?>()

/**Checks the tokenCache for a valid JWT and converts it to a UserInfo object
 * @param accessToken The access token sent by the user.
 * @return A userinfo object if the JWT is valid or null to indicate the need for a refresh.
 * */
fun getValidatedUserDataFromCache(accessToken: String): UserInfo? {
    // Check the cache for a token.
    val token = tokenCache[accessToken] ?: return null

    // Attempt to verify the token.
    val verified = verifier.verify(token)

    // If the token is invalid remove it from the cache and return null.
    if (verified == null) {
        tokenCache.remove(accessToken)
        return null
    }

    // Otherwise construct and return the UserInfo if valid token is found.
    return UserInfo(
        id = verified.payload.subject,
        name = verified.payload["name"] as String
    )
}