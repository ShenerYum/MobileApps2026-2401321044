package com.budgeteer.app.data.remote.api

import com.budgeteer.app.data.remote.model.FrankfurterResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FrankfurterApiService {

    @GET("latest")
    suspend fun getLatestRates(
        @Query("from") baseCurrency: String = "EUR"
    ): FrankfurterResponse

    @GET("{date}")
    suspend fun getHistoricalRates(
        @Path("date") date: String,
        @Query("from") baseCurrency: String = "EUR"
    ): FrankfurterResponse
}
