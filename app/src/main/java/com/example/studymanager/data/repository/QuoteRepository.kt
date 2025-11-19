// data/repository/QuoteRepository.kt
package com.example.studymanager.data.repository

import com.example.studymanager.data.local.dao.QuoteDao
import com.example.studymanager.data.local.entity.Quote
import com.example.studymanager.data.remote.api.QuoteApiService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class QuoteRepository @Inject constructor(
    private val quoteDao: QuoteDao,
    private val quoteApiService: QuoteApiService
) {
    fun getLatestQuote(): Flow<Quote?> = quoteDao.getLatestQuote()

    suspend fun fetchAndSaveQuote(): Result<Quote> {
        return try {
            val response = quoteApiService.getRandomQuote()
            val quote = Quote(
                text = response.content,
                author = response.author
            )
            quoteDao.deleteAllQuotes()
            quoteDao.insertQuote(quote)
            Result.success(quote)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}