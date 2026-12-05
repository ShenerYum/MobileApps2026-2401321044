package com.budgeteer.app.data.repository

import com.budgeteer.app.data.local.dao.CurrencyRateDao
import com.budgeteer.app.data.mapper.toDomain
import com.budgeteer.app.data.mapper.toEntity
import com.budgeteer.app.data.remote.datasource.ExchangeRateRemoteDataSource
import com.budgeteer.app.domain.model.CurrencyCode
import com.budgeteer.app.domain.model.CurrencyRate
import com.budgeteer.app.domain.repository.CurrencyRateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyRateRepositoryImpl @Inject constructor(
    private val currencyRateDao: CurrencyRateDao,
    private val remoteDataSource: ExchangeRateRemoteDataSource? = null
) : CurrencyRateRepository {

    override suspend fun getLatestRate(baseCurrency: CurrencyCode, quoteCurrency: CurrencyCode): CurrencyRate? {
        if (baseCurrency == quoteCurrency) {
            return CurrencyRate(
                id = 0L,
                baseCurrency = baseCurrency,
                quoteCurrency = quoteCurrency,
                rate = BigDecimal.ONE,
                rateDate = LocalDate.now(),
                provider = "Identity",
                fetchedAt = Instant.now()
            )
        }
        return currencyRateDao.getLatestRate(baseCurrency.code, quoteCurrency.code)?.toDomain()
    }

    override fun observeLatestRate(baseCurrency: CurrencyCode, quoteCurrency: CurrencyCode): Flow<CurrencyRate?> {
        return currencyRateDao.observeLatestRate(baseCurrency.code, quoteCurrency.code).map { it?.toDomain() }
    }

    override fun observeAllRates(): Flow<List<CurrencyRate>> {
        return currencyRateDao.observeAllRates().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveRates(rates: List<CurrencyRate>) {
        val entities = rates.map { it.toEntity() }
        currencyRateDao.upsertRates(entities)
    }

    override suspend fun resolveHistoricalRate(
        baseCurrency: CurrencyCode,
        quoteCurrency: CurrencyCode,
        date: LocalDate
    ): CurrencyRate? {
        if (baseCurrency == quoteCurrency) {
            return CurrencyRate(
                id = 0L,
                baseCurrency = baseCurrency,
                quoteCurrency = quoteCurrency,
                rate = BigDecimal.ONE,
                rateDate = date,
                provider = "Identity",
                fetchedAt = Instant.now()
            )
        }

        val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val cached = currencyRateDao.getHistoricalRateOnOrBeforeDate(baseCurrency.code, quoteCurrency.code, dateStr)
        if (cached != null) {
            return cached.toDomain()
        }

        if (remoteDataSource != null) {
            return try {
                val fetched = remoteDataSource.getHistoricalRates(date, baseCurrency)
                saveRates(fetched)
                fetched.find { it.quoteCurrency == quoteCurrency }
            } catch (e: Exception) {
                currencyRateDao.getLatestRate(baseCurrency.code, quoteCurrency.code)?.toDomain()
            }
        }

        return currencyRateDao.getLatestRate(baseCurrency.code, quoteCurrency.code)?.toDomain()
    }

    override suspend fun refreshLatestRates(baseCurrency: CurrencyCode): Result<List<CurrencyRate>> {
        if (remoteDataSource == null) {
            return Result.failure(IllegalStateException("Remote data source not available"))
        }

        return try {
            val rates = remoteDataSource.getLatestRates(baseCurrency)
            saveRates(rates)
            Result.success(rates)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
