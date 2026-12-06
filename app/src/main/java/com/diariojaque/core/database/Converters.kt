package com.diariojaque.core.database

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Datas ISO (`YYYY-MM-DD`), horas `HH:MM`, instantes em epoch ms (research.md §R4). */
class Converters {
    private val time = DateTimeFormatter.ofPattern("HH:mm")

    @TypeConverter
    fun dateToText(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun textToDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun timeToText(value: LocalTime?): String? = value?.format(time)

    @TypeConverter
    fun textToTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it, time) }

    @TypeConverter
    fun instantToMillis(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun millisToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)
}
