package com.mmdparsadev.cheghad.data.api

import com.mmdparsadev.cheghad.data.models.CurrencyResponse
import com.mmdparsadev.cheghad.data.models.HistorySeriesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface CheghadApi {
    @GET("api/currencies")
    suspend fun getLivePrices(): CurrencyResponse

    @GET("api/currencies/history")
    suspend fun getHistory(
        @Query("symbol") symbol: String,
        @Query("range") range: String
    ): List<Double>

    @GET("api/currencies/history_series")
    suspend fun getHistorySeries(
        @Query("symbol") symbol: String,
        @Query("range") range: String
    ): HistorySeriesResponse
}
