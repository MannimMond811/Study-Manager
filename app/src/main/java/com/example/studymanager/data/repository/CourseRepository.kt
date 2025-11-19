// data/repository/CourseRepository.kt
package com.example.studymanager.data.repository

import com.example.studymanager.data.local.dao.CourseDao
import com.example.studymanager.data.local.entity.Course
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CourseRepository @Inject constructor(
    private val courseDao: CourseDao
) {
    fun getAllCourses(): Flow<List<Course>> = courseDao.getAllCourses()

    suspend fun getCourseById(id: Int): Course? = courseDao.getCourseById(id)

    suspend fun insertCourse(course: Course) = courseDao.insertCourse(course)

    suspend fun updateCourse(course: Course) = courseDao.updateCourse(course)

    suspend fun deleteCourse(course: Course) = courseDao.deleteCourse(course)
}