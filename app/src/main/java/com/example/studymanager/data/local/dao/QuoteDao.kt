// data/local/dao/QuoteDao.kt
package com.example.studymanager.data.local.dao

import androidx.room.*
import com.example.studymanager.data.local.entity.Quote
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY fetchedAt DESC LIMIT 1")
    fun getLatestQuote(): Flow<Quote?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: Quote)

    @Query("DELETE FROM quotes")
    suspend fun deleteAllQuotes()
}