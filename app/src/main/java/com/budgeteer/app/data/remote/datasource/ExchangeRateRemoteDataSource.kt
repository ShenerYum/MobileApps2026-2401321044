package com.budgeteer.app.data.remote.datasource

import com.budgeteer.app.data.remote.api.FrankfurterApiService
import com.budgeteer.app.data.remote.model.FrankfurterResponse
import com.budgeteer.app.domain.model.CurrencyCode
import com.budgeteer.app.domain.model.CurrencyRate
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

interface ExchangeRateRemoteDataSource {
    suspend fun getLatestRates(baseCurrency: CurrencyCode = CurrencyCode.EUR): List<CurrencyRate>
    suspend fun getHistoricalRates(date: LocalDate, baseCurrency: CurrencyCode = CurrencyCode.EUR): List<CurrencyRate>
}

class ExchangeRateRemoteDataSourceImpl(
    private val apiService: FrankfurterApiService
) : ExchangeRateRemoteDataSource {

    override suspend fun getLatestRates(baseCurrency: CurrencyCode): List<CurrencyRate> {
        val response = apiService.getLatestRates(baseCurrency.code)
        return parseResponse(response, baseCurrency)
    }

    override suspend fun getHistoricalRates(date: LocalDate, baseCurrency: CurrencyCode): List<CurrencyRate> {
        val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val response = apiService.getHistoricalRates(dateString, baseCurrency.code)
        return parseResponse(response, baseCurrency)
    }

    private fun parseResponse(response: FrankfurterResponse, baseCurrency: CurrencyCode): List<CurrencyRate> {
        val ratesMap = response.rates ?: emptyMap()
        val rateDate = response.date?.let { LocalDate.parse(it) } ?: LocalDate.now()
        val fetchedAt = Instant.now()

        return ratesMap.mapNotNull { (quoteCodeStr, rateValue) ->
            if (rateValue <= BigDecimal.ZERO) return@mapNotNull null
            val quoteCode = CurrencyCode.fromCode(quoteCodeStr) ?: return@mapNotNull null
            CurrencyRate(
                id = 0L,
                baseCurrency = baseCurrency,
                quoteCurrency = quoteCode,
                rate = rateValue,
                rateDate = rateDate,
                provider = "Frankfurter (ECB)",
                fetchedAt = fetchedAt
            )
        }
    }
}
