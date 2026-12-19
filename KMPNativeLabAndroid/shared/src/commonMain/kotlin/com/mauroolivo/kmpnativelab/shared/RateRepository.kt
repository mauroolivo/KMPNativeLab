package com.mauroolivo.kmpnativelab.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val DEFAULT_RATE_RESPONSE = """{"rates":{"EUR_USD":1085000}}"""
private const val FIXTURE_RESPONSE_DELAY_MILLIS = 1_500L

data class RateQuote(
    val source: Currency,
    val destination: Currency,
    val rateMillionths: Long
)

sealed interface RateResult {
    data class Success(val quote: RateQuote) : RateResult
    data class HttpFailure(val statusCode: Int) : RateResult
    data object InvalidResponse : RateResult
    data object MissingRate : RateResult
}

class RateRepository private constructor(private val client: HttpClient) {
    constructor() : this(createRateClient(fixtureEngine()))

    internal constructor(engine: HttpClientEngine) : this(createRateClient(engine))

    suspend fun loadRate(source: Currency, destination: Currency): RateResult {
        val response = client.get("$FIXTURE_BASE_URL/rates")

        if (!response.status.isSuccess()) return RateResult.HttpFailure(response.status.value)

        val rates = try {
            response.body<RateResponse>().rates
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: JsonConvertException) {
            return RateResult.InvalidResponse
        }

        val rate = rates["${source.name}_${destination.name}"] ?: return RateResult.MissingRate
        if (rate <= 0) return RateResult.InvalidResponse
        return RateResult.Success(RateQuote(source, destination, rate))
    }

    fun observeFixtureUpdates(): Flow<RateQuote> = flow {
        emit(RateQuote(Currency.EUR, Currency.USD, EUR_TO_USD_RATE))
        delay(FIXTURE_UPDATE_DELAY_MILLIS)
        emit(RateQuote(Currency.EUR, Currency.USD, NEXT_EUR_TO_USD_RATE))
    }

    fun close() {
        client.close()
    }

    private companion object {
        const val FIXTURE_BASE_URL = "https://fixture.invalid"
        const val EUR_TO_USD_RATE = 1_085_000L
        const val NEXT_EUR_TO_USD_RATE = 1_090_000L
        const val FIXTURE_UPDATE_DELAY_MILLIS = 250L
    }
}

@Serializable
private data class RateResponse(val rates: Map<String, Long>)

private fun createRateClient(engine: HttpClientEngine): HttpClient {
    val json = Json { ignoreUnknownKeys = true }
    return HttpClient(engine) {
        expectSuccess = false
        install(ContentNegotiation) { json(json) }
    }
}

private fun fixtureEngine() = MockEngine {
    delay(FIXTURE_RESPONSE_DELAY_MILLIS)
    respond(
        content = DEFAULT_RATE_RESPONSE,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
    )
}
