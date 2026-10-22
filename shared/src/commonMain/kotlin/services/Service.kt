package services

import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.websocket.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.serializer
import model.*


abstract class Service(
    val apiUrl: String = ApiUrl,
    val targetPort: Int = 8080,
    val client : HttpClient
) {
    protected suspend inline fun <reified T> getDeserialized(
        path: String,
        noinline params: ParametersBuilder.() -> Unit = {}
    ): T {
        return format.decodeFromString<T>(getFrom(path, params).bodyAsText())
    }

    protected inline fun <reified T> getWebsocketFlow(id: Int? = null, path: String) : Flow<T> {
        return flow {
            client.wss(method = HttpMethod.Get, host = apiUrl, port = targetPort, path = path) {
                while (true) {
                    // Send the id if it is not null
                    id?.let { send(it.toString())}
                    val othersMessage = incoming.receive() as? Frame.Text
                    val list = format.decodeFromString<T>(othersMessage!!.readText())
                    emit(list)
                }
            }
        }
    }

    protected suspend fun postTo(path: String, json:  JsonObjectBuilder.() -> Unit) {
        client.post {
            url {
                protocol= URLProtocol.HTTPS
                host = apiUrl
                port = targetPort
                path(path)
            }
            setBody(buildJsonObject(json).toString())
        }
    }

    protected suspend fun deleteFrom(path: String, params : ParametersBuilder.() -> Unit) {
        client.delete {
            url {
                protocol= URLProtocol.HTTPS
                host = apiUrl
                port = targetPort
                path(path)
                parameters.params()
            }
        }
    }

    protected suspend fun getFrom(path: String, params :  ParametersBuilder.() -> Unit ): HttpResponse {
        return client.get {
            url {
                protocol= URLProtocol.HTTPS
                host = apiUrl
                port = targetPort
                path(path)
                parameters.params()
            }
        }
    }


    private val module = SerializersModule {
        polymorphic(
            baseClass = ItemInterface::class,
            actualClass = Item::class,
            actualSerializer = serializer(),
        )
        polymorphic(
            baseClass = ItemInterface::class,
            actualClass = Weapon::class,
            actualSerializer = serializer(),
        )
        polymorphic(
            baseClass = ItemInterface::class,
            actualClass = Shield::class,
            actualSerializer = serializer(),
        )
        polymorphic(
            baseClass = ItemInterface::class,
            actualClass = Currency::class,
            actualSerializer = serializer(),
        )
        polymorphic(
            baseClass = ItemInterface::class,
            actualClass = Armor::class,
            actualSerializer = serializer(),
        )
    }
    val format = Json { serializersModule = module; ignoreUnknownKeys = true; encodeDefaults = true; explicitNulls = false; allowStructuredMapKeys = true}


}