package com.mauroolivo.kmpnativelabandroid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mauroolivo.kmpnativelab.shared.Currency
import com.mauroolivo.kmpnativelab.shared.RateQuote
import com.mauroolivo.kmpnativelab.shared.RateRepository
import com.mauroolivo.kmpnativelab.shared.RateResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

internal interface RateDataSource {
    suspend fun loadRate(source: Currency, destination: Currency): RateResult
    fun observeFixtureUpdates(): Flow<RateQuote>
    fun close()
}

private class SharedRateDataSource(
    private val repository: RateRepository = RateRepository()
) : RateDataSource {
    override suspend fun loadRate(source: Currency, destination: Currency) =
        repository.loadRate(source, destination)

    override fun observeFixtureUpdates() = repository.observeFixtureUpdates()

    override fun close() = repository.close()
}

internal sealed interface RateLoadState {
    data object Idle : RateLoadState
    data object Loading : RateLoadState
    data class Loaded(val quote: RateQuote) : RateLoadState
    data class Failed(val message: String) : RateLoadState
}

internal data class RateScreenState(
    val loadState: RateLoadState = RateLoadState.Idle,
    val observedQuote: RateQuote? = null,
    val isObserving: Boolean = false
)

internal class RateViewModel(
    private val dataSource: RateDataSource = SharedRateDataSource()
) : ViewModel() {
    private val mutableState = MutableStateFlow(RateScreenState())
    val state: StateFlow<RateScreenState> = mutableState.asStateFlow()

    private var loadJob: Job? = null
    private var updatesJob: Job? = null
    private var lastSource = Currency.EUR
    private var lastDestination = Currency.USD

    fun refresh(source: Currency, destination: Currency) {
        lastSource = source
        lastDestination = destination
        loadJob?.cancel()
        mutableState.update { it.copy(loadState = RateLoadState.Loading) }
        loadJob = viewModelScope.launch {
            try {
                when (val result = dataSource.loadRate(source, destination)) {
                    is RateResult.Success -> mutableState.update {
                        it.copy(loadState = RateLoadState.Loaded(result.quote))
                    }
                    is RateResult.HttpFailure -> mutableState.update {
                        it.copy(loadState = RateLoadState.Failed("Rate service returned HTTP ${result.statusCode}."))
                    }
                    RateResult.InvalidResponse -> mutableState.update {
                        it.copy(loadState = RateLoadState.Failed("The rate response was invalid."))
                    }
                    RateResult.MissingRate -> mutableState.update {
                        it.copy(loadState = RateLoadState.Failed("No async rate is available for this currency pair."))
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (failure: IOException) {
                mutableState.update {
                    it.copy(
                        loadState = RateLoadState.Failed(
                            failure.message?.takeIf(String::isNotBlank) ?: "The rate request failed."
                        )
                    )
                }
            }
        }
    }

    fun retry() = refresh(lastSource, lastDestination)

    fun observeUpdates() {
        updatesJob?.cancel()
        mutableState.update { it.copy(observedQuote = null, isObserving = true) }
        updatesJob = viewModelScope.launch {
            try {
                dataSource.observeFixtureUpdates().collect { quote ->
                    mutableState.update { it.copy(observedQuote = quote) }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } finally {
                if (kotlin.coroutines.coroutineContext[Job]?.isActive == true) {
                    mutableState.update { it.copy(isObserving = false) }
                }
            }
        }
    }

    fun stopObserving() {
        updatesJob?.cancel()
        updatesJob = null
        mutableState.update { it.copy(isObserving = false) }
    }

    override fun onCleared() {
        loadJob?.cancel()
        updatesJob?.cancel()
        dataSource.close()
        super.onCleared()
    }
}
