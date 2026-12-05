package com.budgeteer.app.data.remote.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class FrankfurterResponse(
    @SerializedName("amount") val amount: BigDecimal?,
    @SerializedName("base") val base: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("rates") val rates: Map<String, BigDecimal>?
)
