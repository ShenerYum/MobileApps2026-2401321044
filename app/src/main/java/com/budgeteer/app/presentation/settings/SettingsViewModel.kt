package com.budgeteer.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgeteer.app.domain.model.CurrencyCode
import com.budgeteer.app.domain.model.CurrencyRate
import com.budgeteer.app.domain.model.Money
import com.budgeteer.app.domain.repository.CurrencyRateRepository
import com.budgeteer.app.domain.repository.UserSettingsRepository
import com.budgeteer.app.presentation.common.formatting.MoneyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate

class SettingsViewModel(
    private val userSettingsRepository: UserSettingsRepository,
    private val currencyRateRepository: CurrencyRateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            combine(
                userSettingsRepository.observeUserSettings(),
                currencyRateRepository.observeAllRates()
            ) { settings, rawRates ->
                val selectedCurrency = settings.displayCurrency

                val eurRatesMap = rawRates.associate { it.quoteCurrency to it.rate } + (CurrencyCode.EUR to BigDecimal.ONE)
                val selectedRateEur = eurRatesMap[selectedCurrency] ?: BigDecimal.ONE

                val convertedRates = CurrencyCode.supportedCurrencies
                    .filter { it != selectedCurrency }
                    .mapNotNull { targetCurrency ->
                        val targetRateEur = eurRatesMap[targetCurrency] ?: return@mapNotNull null
                        val crossRate = targetRateEur.divide(selectedRateEur, 6, RoundingMode.HALF_UP)
                            .setScale(4, RoundingMode.HALF_UP)

                        val sampleRawRate = rawRates.find { it.quoteCurrency == targetCurrency }
                        CurrencyRate(
                            id = sampleRawRate?.id ?: 0L,
                            baseCurrency = selectedCurrency,
                            quoteCurrency = targetCurrency,
                            rate = crossRate,
                            rateDate = sampleRawRate?.rateDate ?: LocalDate.now(),
                            provider = sampleRawRate?.provider ?: "Frankfurter (ECB)",
                            fetchedAt = sampleRawRate?.fetchedAt ?: Instant.now()
                        )
                    }

                SettingsUiState(
                    isLoading = false,
                    userSettings = settings,
                    defaultBudgetUiModel = MoneyFormatter.toUiModel(settings.defaultMonthlyBudgetEur),
                    availableCurrencies = CurrencyCode.supportedCurrencies,
                    cachedRates = convertedRates
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun onDisplayCurrencySelected(currencyCode: CurrencyCode) {
        viewModelScope.launch {
            val current = userSettingsRepository.getUserSettings()
            userSettingsRepository.saveUserSettings(current.copy(displayCurrency = currencyCode))
        }
    }

    fun onUpdateDefaultMonthlyBudget(newAmount: BigDecimal) {
        viewModelScope.launch {
            val current = userSettingsRepository.getUserSettings()
            val updated = current.copy(defaultMonthlyBudgetEur = Money.eur(newAmount))
            userSettingsRepository.saveUserSettings(updated)
        }
    }

    fun onRefreshExchangeRates() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            currencyRateRepository.refreshLatestRates(CurrencyCode.EUR)
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
}
