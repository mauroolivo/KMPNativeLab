package com.mauroolivo.kmpnativelab.shared

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RateRepositoryTest {
    @Test
    fun loadsAndMapsTheFixtureRate() = runTest {
        val repository = RateRepository()
        try {
            assertEquals(
                RateResult.Success(RateQuote(Currency.EUR, Currency.USD, 1_085_000)),
                repository.loadRate(Currency.EUR, Currency.USD)
            )
        } finally {
            repository.close()
        }
    }

    @Test
    fun rejectsMalformedJsonAndInvalidRates() = runTest {
        val malformed = repository("""{"rates":{"EUR_USD":"not-a-number"}}""")
        val nonPositive = repository("""{"rates":{"EUR_USD":0}}""")
        try {
            assertEquals(RateResult.InvalidResponse, malformed.loadRate(Currency.EUR, Currency.USD))
            assertEquals(RateResult.InvalidResponse, nonPositive.loadRate(Currency.EUR, Currency.USD))
        } finally {
            malformed.close()
            nonPositive.close()
        }
    }

    @Test
    fun reportsMissingRatesAndHttpFailures() = runTest {
        val missing = repository("""{"rates":{}}""")
        val unavailable = repository("""{"error":"unavailable"}""", HttpStatusCode.ServiceUnavailable)
        try {
            assertEquals(RateResult.MissingRate, missing.loadRate(Currency.EUR, Currency.USD))
            assertEquals(RateResult.HttpFailure(503), unavailable.loadRate(Currency.EUR, Currency.USD))
        } finally {
            missing.close()
            unavailable.close()
        }
    }

    @Test
    fun emitsDeterministicFixtureUpdates() = runTest {
        val repository = repository("""{"rates":{"EUR_USD":1085000}}""")
        try {
            val updates = mutableListOf<RateQuote>()
            val job = backgroundScope.launch { repository.observeFixtureUpdates().toList(updates) }
            runCurrent()
            advanceTimeBy(250)
            runCurrent()
            job.join()
            assertEquals(
                listOf(
                    RateQuote(Currency.EUR, Currency.USD, 1_085_000),
                    RateQuote(Currency.EUR, Currency.USD, 1_090_000)
                ),
                updates
            )
        } finally {
            repository.close()
        }
    }

    @Test
    fun cancellingCollectionStopsFurtherFixtureUpdates() = runTest {
        val repository = repository("""{"rates":{"EUR_USD":1085000}}""")
        try {
            val updates = mutableListOf<RateQuote>()
            val job = backgroundScope.launch {
                repository.observeFixtureUpdates().collect { updates += it }
            }
            runCurrent()
            job.cancelAndJoin()
            advanceTimeBy(250)
            runCurrent()
            assertEquals(listOf(RateQuote(Currency.EUR, Currency.USD, 1_085_000)), updates)
        } finally {
            repository.close()
        }
    }

    @Test
    fun cancellingRequestCancelsTheUnderlyingEngineCall() = runTest {
        val requestStarted = CompletableDeferred<Unit>()
        val requestCancelled = CompletableDeferred<Unit>()
        val engine = MockEngine {
            requestStarted.complete(Unit)
            try {
                awaitCancellation()
            } finally {
                requestCancelled.complete(Unit)
            }
        }
        val repository = RateRepository(engine)
        try {
            val request = backgroundScope.launch {
                repository.loadRate(Currency.EUR, Currency.USD)
            }
            requestStarted.await()
            request.cancelAndJoin()
            runCurrent()
            assertTrue(requestCancelled.isCompleted)
        } finally {
            repository.close()
        }
    }

    private fun repository(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK
    ): RateRepository {
        val engine = MockEngine {
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        return RateRepository(engine)
    }
}
