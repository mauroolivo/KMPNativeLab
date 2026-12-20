package com.mauroolivo.kmpnativelab.shared

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class RateRepositoryBridgeTest {
    @Test
    fun reportsRequestCompletionAfterFixtureDelay() = runTest {
        val bridge = RateRepositoryBridge(RateRepository(), UnconfinedTestDispatcher(testScheduler))
        val terminal = CompletableDeferred<RateBridgeTerminal>()
        try {
            bridge.startRateRequest(Currency.EUR, Currency.USD) { terminal.complete(it) }
            runCurrent()
            advanceTimeBy(1_500)
            runCurrent()

            assertEquals(
                RateBridgeTerminal.RequestCompleted(
                    RateResult.Success(RateQuote(Currency.EUR, Currency.USD, 1_085_000))
                ),
                terminal.await()
            )
        } finally {
            bridge.close()
        }
    }

    @Test
    fun cancellationBeforeCoroutineStartsReportsOneTerminalEvent() = runTest {
        val bridge = RateRepositoryBridge(RateRepository(), StandardTestDispatcher(testScheduler))
        val terminal = mutableListOf<RateBridgeTerminal>()
        try {
            val handle = bridge.startRateRequest(Currency.EUR, Currency.USD, terminal::add)
            handle.cancel()
            runCurrent()

            assertEquals(listOf<RateBridgeTerminal>(RateBridgeTerminal.Cancelled), terminal)
        } finally {
            bridge.close()
            runCurrent()
        }
    }

    @Test
    fun cancellingSuspendedRequestReportsCancellationOnce() = runTest {
        val bridge = RateRepositoryBridge(RateRepository(), UnconfinedTestDispatcher(testScheduler))
        val terminal = mutableListOf<RateBridgeTerminal>()
        try {
            val handle = bridge.startRateRequest(Currency.EUR, Currency.USD, terminal::add)
            runCurrent()
            handle.cancel()
            runCurrent()

            assertEquals(listOf<RateBridgeTerminal>(RateBridgeTerminal.Cancelled), terminal)
        } finally {
            bridge.close()
        }
    }

    @Test
    fun cancellingFixtureStreamReportsCancellationAndStopsUpdates() = runTest {
        val bridge = RateRepositoryBridge(RateRepository(), UnconfinedTestDispatcher(testScheduler))
        val updates = mutableListOf<RateQuote>()
        val terminal = mutableListOf<RateBridgeTerminal>()
        try {
            val handle = bridge.startFixtureUpdates(updates::add, terminal::add)
            runCurrent()
            handle.cancel()
            runCurrent()
            advanceTimeBy(250)
            runCurrent()

            assertEquals(listOf(RateQuote(Currency.EUR, Currency.USD, 1_085_000)), updates)
            assertEquals(listOf<RateBridgeTerminal>(RateBridgeTerminal.Cancelled), terminal)
        } finally {
            bridge.close()
        }
    }
}
