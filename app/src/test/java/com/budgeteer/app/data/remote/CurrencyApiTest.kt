package com.budgeteer.app.data.remote

import com.budgeteer.app.data.remote.api.FrankfurterApiService
import com.budgeteer.app.data.remote.datasource.ExchangeRateRemoteDataSourceImpl
import com.budgeteer.app.data.remote.model.FrankfurterResponse
import com.budgeteer.app.domain.model.CurrencyCode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class CurrencyApiTest {

    private class FakeFrankfurterApiService : FrankfurterApiService {
        override suspend fun getLatestRates(baseCurrency: String): FrankfurterResponse {
            return FrankfurterResponse(
                amount = BigDecimal.ONE,
                base = baseCurrency,
                date = "2026-11-20",
                rates = mapOf(
                    "USD" to BigDecimal("1.0850"),
                    "BGN" to BigDecimal("1.9558"),
                    "JPY" to BigDecimal("164.50")
                )
            )
        }

        override suspend fun getHistoricalRates(date: String, baseCurrency: String): FrankfurterResponse {
            return FrankfurterResponse(
                amount = BigDecimal.ONE,
                base = baseCurrency,
                date = date,
                rates = mapOf(
                    "USD" to BigDecimal("1.0700"),
                    "BGN" to BigDecimal("1.9558")
                )
            )
        }
    }

    @Test
    fun testRemoteDataSourceLatestRatesParsing() = runTest {
        val fakeApi = FakeFrankfurterApiService()
        val dataSource = ExchangeRateRemoteDataSourceImpl(fakeApi)

        val rates = dataSource.getLatestRates(CurrencyCode.EUR)
        assertEquals(3, rates.size)

        val usdRate = rates.find { it.quoteCurrency == CurrencyCode.USD }
        assertNotNull(usdRate)
        assertEquals(BigDecimal("1.0850"), usdRate!!.rate)
        assertEquals("Frankfurter (ECB)", usdRate.provider)
    }

    @Test
    fun testRemoteDataSourceHistoricalRatesParsing() = runTest {
        val fakeApi = FakeFrankfurterApiService()
        val dataSource = ExchangeRateRemoteDataSourceImpl(fakeApi)

        val rates = dataSource.getHistoricalRates(java.time.LocalDate.of(2026, 11, 10), CurrencyCode.EUR)
        assertEquals(2, rates.size)

        val usdRate = rates.find { it.quoteCurrency == CurrencyCode.USD }
        assertNotNull(usdRate)
        assertEquals(BigDecimal("1.0700"), usdRate!!.rate)
    }
}
