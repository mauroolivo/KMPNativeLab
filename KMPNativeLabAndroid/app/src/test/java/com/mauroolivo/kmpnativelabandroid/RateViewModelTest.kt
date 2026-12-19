package com.mauroolivo.kmpnativelabandroid

import androidx.lifecycle.ViewModelStore
import com.mauroolivo.kmpnativelab.shared.Currency
import com.mauroolivo.kmpnativelab.shared.RateQuote
import com.mauroolivo.kmpnativelab.shared.RateResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class RateViewModelTest {
    private val dispatcher: TestDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(dispatcher)

    @Test
    fun missingRateCanBeRetriedSuccessfully() = runTest {
        val source = FakeRateDataSource(
            results = ArrayDeque(
                listOf(
                    RateResult.MissingRate,
                    RateResult.Success(RateQuote(Currency.EUR, Currency.USD, 1_085_000))
                )
            )
        )
        val viewModel = RateViewModel(source)

        viewModel.refresh(Currency.USD, Currency.EUR)
        runCurrent()
        assertEquals(
            RateLoadState.Failed("No async rate is available for this currency pair."),
            viewModel.state.value.loadState
        )

        viewModel.retry()
        advanceUntilIdle()
        assertEquals(
            RateLoadState.Loaded(RateQuote(Currency.EUR, Currency.USD, 1_085_000)),
            viewModel.state.value.loadState
        )
        clear(viewModel)
        assertTrue(source.closed)
    }

    @Test
    fun repeatedRefreshCancelsSupersededRequest() = runTest {
        val source = FakeRateDataSource()
        val firstStarted = CompletableDeferred<Unit>()
        val cancellations = mutableListOf<CompletableDeferred<Unit>>()
        source.loader = { _, _ ->
            val cancelled = CompletableDeferred<Unit>()
            cancellations += cancelled
            if (cancellations.size == 1) firstStarted.complete(Unit)
            try {
                awaitCancellation()
            } finally {
                cancelled.complete(Unit)
            }
        }
        val viewModel = RateViewModel(source)

        viewModel.refresh(Currency.EUR, Currency.USD)
        runCurrent()
        assertTrue(firstStarted.isCompleted)
        viewModel.refresh(Currency.EUR, Currency.USD)
        runCurrent()

        assertTrue(cancellations.first().isCompleted)
        assertEquals(RateLoadState.Loading, viewModel.state.value.loadState)
        clear(viewModel)
        runCurrent()
        assertTrue(cancellations.last().isCompleted)
    }

    @Test
    fun stoppingUpdatesCancelsFlowCollection() = runTest {
        val source = FakeRateDataSource()
        var collectionCancelled = false
        source.updates = flow {
            try {
                emit(RateQuote(Currency.EUR, Currency.USD, 1_085_000))
                awaitCancellation()
            } finally {
                collectionCancelled = true
            }
        }
        val viewModel = RateViewModel(source)

        viewModel.observeUpdates()
        runCurrent()
        assertTrue(viewModel.state.value.isObserving)
        assertEquals(
            RateQuote(Currency.EUR, Currency.USD, 1_085_000),
            viewModel.state.value.observedQuote
        )

        viewModel.stopObserving()
        runCurrent()
        assertFalse(viewModel.state.value.isObserving)
        assertTrue(collectionCancelled)
        clear(viewModel)
    }

    private fun clear(viewModel: RateViewModel) {
        ViewModelStore().apply {
            put("rate-view-model", viewModel)
            clear()
        }
    }
}

private class FakeRateDataSource(
    private val results: ArrayDeque<RateResult> = ArrayDeque()
) : RateDataSource {
    var loader: suspend (Currency, Currency) -> RateResult = { _, _ ->
        results.removeFirstOrNull() ?: RateResult.MissingRate
    }
    var updates: Flow<RateQuote> = flow { }
    var closed = false

    override suspend fun loadRate(source: Currency, destination: Currency) = loader(source, destination)
    override fun observeFixtureUpdates() = updates
    override fun close() {
        closed = true
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher
) : TestWatcher() {
    override fun starting(description: Description) {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        kotlinx.coroutines.Dispatchers.resetMain()
    }
}
