package com.example.myapplication.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Lesson(
    val time: String = "",
    val subject: String = "",
    val teacher: String = "",
    val room: String = "",
    val type: String = ""
) : Parcelable