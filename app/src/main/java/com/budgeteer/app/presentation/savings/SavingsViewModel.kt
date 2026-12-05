package com.budgeteer.app.presentation.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgeteer.app.domain.repository.CurrencyRateRepository
import com.budgeteer.app.domain.repository.SavingsTransferRepository
import com.budgeteer.app.domain.repository.UserSettingsRepository
import com.budgeteer.app.presentation.common.formatting.DateFormatter
import com.budgeteer.app.presentation.common.formatting.MoneyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SavingsViewModel(
    private val savingsTransferRepository: SavingsTransferRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val currencyRateRepository: CurrencyRateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsUiState())
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    init {
        observeSavingsData()
    }

    private fun observeSavingsData() {
        viewModelScope.launch {
            combine(
                savingsTransferRepository.observeTotalSavingsBalanceEur(),
                savingsTransferRepository.observeAllSavingsTransfers(),
                userSettingsRepository.observeUserSettings(),
                currencyRateRepository.observeAllRates()
            ) { totalBalance, transfers, settings, rates ->
                val displayCurrency = settings.displayCurrency
                val displayRate = rates.find { it.quoteCurrency == displayCurrency }?.rate

                val transferItems = transfers.sortedByDescending { it.period }.map { transfer ->
                    SavingsTransferItemUiModel(
                        id = transfer.id,
                        period = transfer.period,
                        formattedPeriod = DateFormatter.formatYearMonth(transfer.period),
                        savedAmountUiModel = MoneyFormatter.toUiModel(
                            money = transfer.savedAmountEur,
                            displayCurrency = displayCurrency,
                            displayRate = displayRate,
                            showExplicitPlusSign = true
                        )
                    )
                }

                SavingsUiState(
                    isLoading = false,
                    totalSavingsBalanceUiModel = MoneyFormatter.toUiModel(totalBalance, displayCurrency, displayRate),
                    transfersHistory = transferItems
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }
}
