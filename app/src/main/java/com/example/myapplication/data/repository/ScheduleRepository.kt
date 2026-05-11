package com.example.myapplication.data.repository

import com.example.myapplication.data.models.Lesson
import com.example.myapplication.data.network.ScheduleApiService
import java.util.*

class ScheduleRepository {

    private val apiService = ScheduleApiService()

    suspend fun getGroupSchedule(groupName: String, date: Date): List<Lesson> {
        return apiService.fetchGroupSchedule(groupName, date)
    }

    fun getGroupsList(): List<String> = apiService.getGroupsList()
}