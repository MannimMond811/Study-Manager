// data/local/dao/StudySessionDao.kt
package com.example.studymanager.data.local.dao

import androidx.room.*
import com.example.studymanager.data.local.entity.StudySession
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<StudySession>>

    @Query("SELECT * FROM study_sessions WHERE courseId = :courseId")
    fun getSessionsByCourse(courseId: Int): Flow<List<StudySession>>

    @Insert
    suspend fun insertSession(session: StudySession)

    @Query("SELECT SUM(duration) FROM study_sessions")
    fun getTotalStudyTime(): Flow<Int?>

    @Query("SELECT SUM(duration) FROM study_sessions WHERE courseId = :courseId")
    fun getTotalStudyTimeByCourse(courseId: Int): Flow<Int?>
}