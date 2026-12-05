package com.budgeteer.app.presentation.common.formatting

import com.budgeteer.app.domain.calculator.CurrencyCalculator
import com.budgeteer.app.domain.model.CurrencyCode
import com.budgeteer.app.domain.model.Money
import com.budgeteer.app.presentation.common.state.MoneyUiModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object MoneyFormatter {

    fun format(
        money: Money,
        locale: Locale = Locale.getDefault(),
        showExplicitPlusSign: Boolean = false
    ): String {
        val numberFormat = NumberFormat.getCurrencyInstance(locale).apply {
            try {
                currency = Currency.getInstance(money.currency.code)
            } catch (e: Exception) {
                // Fallback for custom 3-letter currency codes
            }
            minimumFractionDigits = money.currency.defaultFractionDigits
            maximumFractionDigits = money.currency.defaultFractionDigits
        }

        val formattedAmount = numberFormat.format(money.amount.abs())

        return when {
            money.isNegative -> "-$formattedAmount"
            money.isPositive && showExplicitPlusSign -> "+$formattedAmount"
            else -> formattedAmount
        }
    }

    fun toUiModel(
        money: Money,
        displayCurrency: CurrencyCode = CurrencyCode.EUR,
        displayRate: BigDecimal? = null,
        locale: Locale = Locale.getDefault(),
        showExplicitPlusSign: Boolean = false
    ): MoneyUiModel {
        val moneyToFormat = if (displayCurrency == CurrencyCode.EUR || displayRate == null) {
            money
        } else {
            CurrencyCalculator.convert(money, displayCurrency, displayRate)
        }

        return MoneyUiModel(
            rawMoney = moneyToFormat,
            formattedText = format(moneyToFormat, locale, showExplicitPlusSign),
            isNegative = moneyToFormat.isNegative,
            isPositive = moneyToFormat.isPositive,
            isZero = moneyToFormat.isZero
        )
    }
}
