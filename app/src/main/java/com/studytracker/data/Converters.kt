package com.studytracker.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun priorityFromString(value: String): Priority = Priority.valueOf(value)

    @TypeConverter
    fun priorityToString(value: Priority): String = value.name
}
