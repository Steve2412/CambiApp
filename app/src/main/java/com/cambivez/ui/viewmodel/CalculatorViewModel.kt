package com.cambivez.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cambivez.domain.model.Currency
import com.cambivez.domain.model.ExchangeRates
import com.cambivez.domain.usecase.GetRatesUseCase
import com.cambivez.domain.usecase.RefreshRatesUseCase
import com.cambivez.ui.state.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val getRatesUseCase: GetRatesUseCase,
    private val refreshRatesUseCase: RefreshRatesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        observeRates()
    }

    private fun observeRates() {
        viewModelScope.launch {
            getRatesUseCase().collect { result ->
                result.fold(
                    onSuccess = { rates ->
                        _uiState.update { state ->
                            val newState = state.copy(rates = rates, isLoadingRates = false, ratesError = null)
                            calculate(newState)
                        }
                    },
                    onFailure = { error ->
                        if (_uiState.value.rates == null) {
                            _uiState.update {
                                it.copy(
                                    isLoadingRates = false,
                                    ratesError = error.message ?: "Tasas no disponibles"
                                )
                            }
                        } else {
                            _uiState.update { it.copy(isLoadingRates = false) }
                        }
                    }
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRates = true) }
            refreshRatesUseCase()
        }
    }

    private fun calculate(state: CalculatorUiState): CalculatorUiState {
        // Convert inputRaw (Spanish format "1.234,56") to Double
        val sanitized = state.inputRaw.replace(".", "").replace(",", ".")
        val amount = sanitized.toDoubleOrNull() ?: 0.0
        val rates = state.rates

        if (rates == null) return state.copy(fromDisplay = state.inputRaw.formatInput(), toDisplay = "0")

        return if (state.activeField == ActiveField.FROM) {
            val result = rates.convert(amount, state.fromCurrency, state.toCurrency)
            state.copy(
                fromDisplay = state.inputRaw.formatInput(),
                toDisplay = result.formatAmount()
            )
        } else {
            val result = rates.convert(amount, state.toCurrency, state.fromCurrency)
            state.copy(
                toDisplay = state.inputRaw.formatInput(),
                fromDisplay = result.formatAmount()
            )
        }
    }

    fun onKeyPress(key: String) {
        _uiState.update { state ->
            val current = state.inputRaw
            val next = when (key) {
                "C" -> "0"
                "⌫" -> if (current.length > 1) current.dropLast(1) else "0"
                "," -> if (current.contains(",")) current else "$current,"
                "+" -> {
                    val sanitized = current.replace(".", "").replace(",", ".")
                    val v = sanitized.toDoubleOrNull() ?: 0.0
                    (v + 1.0).toBigDecimal().toPlainString().replace(".", ",")
                }
                "-" -> {
                    val sanitized = current.replace(".", "").replace(",", ".")
                    val v = sanitized.toDoubleOrNull() ?: 0.0
                    if (v >= 1.0) (v - 1.0).toBigDecimal().toPlainString().replace(".", ",")
                    else "0"
                }
                else -> {
                    if (current == "0") key
                    else {
                        val commaIndex = current.indexOf(",")
                        if (commaIndex >= 0 && current.length - commaIndex > 4) current
                        else current + key
                    }
                }
            }
            calculate(state.copy(inputRaw = next))
        }
    }

    fun setFromCurrency(currency: Currency) {
        _uiState.update { state ->
            val newToCurrency = if (currency == state.toCurrency) {
                if (state.bottomCurrencies.contains(Currency.VES) && currency != Currency.VES) Currency.VES
                else if (state.bottomCurrencies.contains(Currency.USD) && currency != Currency.USD) Currency.USD
                else state.bottomCurrencies.first { it != currency }
            } else state.toCurrency

            val newState = state.copy(
                fromCurrency = currency,
                toCurrency = newToCurrency
            )
            calculate(newState)
        }
    }

    fun setToCurrency(currency: Currency) {
        _uiState.update { state ->
            val newFromCurrency = if (currency == state.fromCurrency) {
                if (state.topCurrencies.contains(Currency.USD) && currency != Currency.USD) Currency.USD
                else if (state.topCurrencies.contains(Currency.VES) && currency != Currency.VES) Currency.VES
                else state.topCurrencies.first { it != currency }
            } else state.fromCurrency

            val newState = state.copy(
                toCurrency = currency,
                fromCurrency = newFromCurrency
            )
            calculate(newState)
        }
    }

    val swapCurrencies: () -> Unit = {
        _uiState.update { state ->
            val newState = state.copy(
                fromCurrency = state.toCurrency,
                toCurrency = state.fromCurrency,
                // Swap the constraints as well
                topCurrencies = state.bottomCurrencies,
                bottomCurrencies = state.topCurrencies
            )
            calculate(newState)
        }
    }

    fun setActiveField(field: ActiveField) {
        _uiState.update { state ->
            if (state.activeField == field) return@update state
            
            val newRawValue = if (field == ActiveField.FROM) state.fromDisplay else state.toDisplay
            val newState = state.copy(
                activeField = field,
                inputRaw = newRawValue.replace(".", "")
            )
            calculate(newState)
        }
    }

    fun onAmountChanged(newValue: String) {
        // Not used as readOnly is true
    }

    fun onDonePressed() {
        _uiState.update { state ->
            calculate(state)
        }
    }

    fun copyResult() {
        val state = _uiState.value
        val text = if (state.activeField == ActiveField.FROM) state.toDisplay else state.fromDisplay
        _uiState.update { it.copy(copyToClipboardEvent = text) }
    }

    fun shareResult() {
        val state = _uiState.value
        val text = buildString {
            append("${state.fromDisplay} ${state.fromCurrency.code} = ")
            append("${state.toDisplay} ${state.toCurrency.code}")
            append("\n🇻🇪 CambiApp")
        }
        _uiState.update { it.copy(shareEvent = text) }
    }

    fun onCopyEventConsumed() = _uiState.update { it.copy(copyToClipboardEvent = null) }
    fun onShareEventConsumed() = _uiState.update { it.copy(shareEvent = null) }
}
