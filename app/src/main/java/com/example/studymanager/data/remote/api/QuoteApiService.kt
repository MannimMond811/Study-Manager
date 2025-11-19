// data/remote/api/QuoteApiService.kt
package com.example.studymanager.data.remote.api

import com.example.studymanager.data.remote.model.QuoteResponse
import retrofit2.http.GET

interface QuoteApiService {
    @GET("random")
    suspend fun getRandomQuote(): QuoteResponse
}