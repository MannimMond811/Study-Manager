// data/repository/StudySessionRepository.kt
package com.example.studymanager.data.repository

import com.example.studymanager.data.local.dao.StudySessionDao
import com.example.studymanager.data.local.entity.StudySession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StudySessionRepository @Inject constructor(
    private val studySessionDao: StudySessionDao
) {
    fun getAllSessions(): Flow<List<StudySession>> = studySessionDao.getAllSessions()

    fun getSessionsByCourse(courseId: Int): Flow<List<StudySession>> =
        studySessionDao.getSessionsByCourse(courseId)

    fun getTotalStudyTime(): Flow<Int?> = studySessionDao.getTotalStudyTime()

    suspend fun insertSession(session: StudySession) = studySessionDao.insertSession(session)
}