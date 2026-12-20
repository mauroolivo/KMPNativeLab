package com.mauroolivo.kmpnativelab.shared

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

sealed interface RateBridgeTerminal {
    data class RequestCompleted(val result: RateResult) : RateBridgeTerminal
    data object StreamCompleted : RateBridgeTerminal
    data class Failed(val message: String) : RateBridgeTerminal
    data object Cancelled : RateBridgeTerminal
}

class RateCancellationHandle internal constructor(private val job: Job) {
    fun cancel() {
        job.cancel()
    }
}

class RateRepositoryBridge internal constructor(
    private val repository: RateRepository,
    dispatcher: CoroutineDispatcher
) {
    constructor() : this(RateRepository(), Dispatchers.Default)

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    fun startRateRequest(
        source: Currency,
        destination: Currency,
        onTerminal: (RateBridgeTerminal) -> Unit
    ): RateCancellationHandle = startOperation(onTerminal) {
        RateBridgeTerminal.RequestCompleted(repository.loadRate(source, destination))
    }

    fun startFixtureUpdates(
        onUpdate: (RateQuote) -> Unit,
        onTerminal: (RateBridgeTerminal) -> Unit
    ): RateCancellationHandle = startOperation(onTerminal) {
        repository.observeFixtureUpdates().collect(onUpdate)
        RateBridgeTerminal.StreamCompleted
    }

    fun close() {
        scope.cancel()
        repository.close()
    }

    private fun startOperation(
        onTerminal: (RateBridgeTerminal) -> Unit,
        operation: suspend () -> RateBridgeTerminal
    ): RateCancellationHandle {
        var result: RateBridgeTerminal? = null
        val job = scope.launch(start = CoroutineStart.LAZY) {
            try {
                result = operation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (failure: Exception) {
                result = RateBridgeTerminal.Failed(
                    failure.message?.takeIf(String::isNotBlank) ?: "The rate operation failed."
                )
            }
        }
        job.invokeOnCompletion { cause ->
            val terminal = when {
                cause is CancellationException -> RateBridgeTerminal.Cancelled
                cause != null -> RateBridgeTerminal.Failed(
                    cause.message?.takeIf(String::isNotBlank) ?: "The rate operation failed."
                )
                else -> result ?: RateBridgeTerminal.Failed("The rate operation completed without a result.")
            }
            onTerminal(terminal)
        }
        job.start()
        return RateCancellationHandle(job)
    }
}
