package com.mauroolivo.kmpnativelabandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mauroolivo.kmpnativelab.shared.ConversionResult
import com.mauroolivo.kmpnativelab.shared.Currency
import com.mauroolivo.kmpnativelab.shared.CurrencyConverter
import com.mauroolivo.kmpnativelab.shared.RateQuote
import com.mauroolivo.kmpnativelabandroid.ui.theme.KMPNativeLabAndroidTheme

class MainActivity : ComponentActivity() {
    private val rateViewModel: RateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KMPNativeLabAndroidTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ConverterScreen(rateViewModel, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
private fun ConverterScreen(viewModel: RateViewModel, modifier: Modifier = Modifier) {
    var amount by rememberSaveable { mutableStateOf("100.00") }
    var source by rememberSaveable { mutableStateOf(Currency.EUR) }
    var destination by rememberSaveable { mutableStateOf(Currency.USD) }
    val result = CurrencyConverter.convert(amount, source, destination)
    val rateState by viewModel.state.collectAsState()

    LaunchedEffect(source, destination) {
        viewModel.refresh(source, destination)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(stringResource(R.string.converter_title), style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            isError = result == ConversionResult.InvalidAmount
        )
        CurrencySelector(stringResource(R.string.source_currency), source) { source = it }
        CurrencySelector(stringResource(R.string.destination_currency), destination) { destination = it }
        when (result) {
            is ConversionResult.Success -> Text(
                stringResource(R.string.conversion_result, formatMinorUnits(result.minorUnits), destination.name),
                style = MaterialTheme.typography.titleLarge
            )
            ConversionResult.InvalidAmount -> Text(
                stringResource(R.string.invalid_amount),
                color = MaterialTheme.colorScheme.error
            )
            ConversionResult.MissingRate -> Text(
                stringResource(R.string.missing_rate),
                color = MaterialTheme.colorScheme.error
            )
            ConversionResult.Overflow -> Text(
                stringResource(R.string.conversion_overflow),
                color = MaterialTheme.colorScheme.error
            )
        }
        Text(stringResource(R.string.async_rate_title), style = MaterialTheme.typography.titleMedium)
        when (val loadState = rateState.loadState) {
            RateLoadState.Idle -> Unit
            RateLoadState.Loading -> {
                Box {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.loading_rate), modifier = Modifier.padding(start = 56.dp, top = 12.dp))
                }
            }
            is RateLoadState.Loaded -> Text(
                stringResource(R.string.loaded_rate, formatRate(loadState.quote), loadState.quote.source.name, loadState.quote.destination.name)
            )
            is RateLoadState.Failed -> Text(loadState.message, color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = {
            if (rateState.loadState is RateLoadState.Failed) {
                viewModel.retry()
            } else {
                viewModel.refresh(source, destination)
            }
        }) {
            Text(
                stringResource(
                    if (rateState.loadState is RateLoadState.Failed) R.string.retry_rate else R.string.refresh_rate
                )
            )
        }
        Text(stringResource(R.string.rate_updates_title), style = MaterialTheme.typography.titleMedium)
        rateState.observedQuote?.let { quote ->
            Text(stringResource(R.string.fixture_update, formatRate(quote), quote.source.name, quote.destination.name))
        }
        Button(onClick = {
            if (rateState.isObserving) viewModel.stopObserving() else viewModel.observeUpdates()
        }) {
            Text(stringResource(if (rateState.isObserving) R.string.stop_updates else R.string.observe_updates))
        }
    }
}

@Composable
private fun CurrencySelector(label: String, selected: Currency, onSelect: (Currency) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        androidx.compose.foundation.layout.Box {
            Button(onClick = { expanded = true }) { Text(selected.name) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                Currency.entries.forEach { currency ->
                    DropdownMenuItem(
                        text = { Text(currency.name) },
                        onClick = {
                            onSelect(currency)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private fun formatMinorUnits(minorUnits: Long): String =
    "${minorUnits / 100}.${(minorUnits % 100).toString().padStart(2, '0')}"

private fun formatRate(quote: RateQuote): String =
    "${quote.rateMillionths / 1_000_000}.${(quote.rateMillionths % 1_000_000).toString().padStart(6, '0')}"

@Preview(showBackground = true)
@Composable
private fun ConverterPreview() {
    KMPNativeLabAndroidTheme {
        ConverterScreen(RateViewModel())
    }
}
