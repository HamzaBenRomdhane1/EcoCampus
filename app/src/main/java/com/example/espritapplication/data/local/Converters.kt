package com.example.espritapplication.data.local

import androidx.room.TypeConverter
import com.example.espritapplication.data.model.Category
import com.example.espritapplication.data.model.ParticipationStatus
import com.example.espritapplication.data.model.ReportStatus
import com.example.espritapplication.data.model.UserRole

class Converters {

    @TypeConverter
    fun fromUserRole(value: UserRole): String = value.name

    @TypeConverter
    fun toUserRole(value: String): UserRole = try {
        UserRole.valueOf(value)
    } catch (e: Exception) {
        UserRole.STUDENT
    }

    @TypeConverter
    fun fromCategory(value: Category): String = value.name

    @TypeConverter
    fun toCategory(value: String): Category = try {
        Category.valueOf(value)
    } catch (e: Exception) {
        Category.NETTOYAGE
    }

    @TypeConverter
    fun fromParticipationStatus(value: ParticipationStatus): String = value.name

    @TypeConverter
    fun toParticipationStatus(value: String): ParticipationStatus = try {
        ParticipationStatus.valueOf(value)
    } catch (e: Exception) {
        ParticipationStatus.EN_ATTENTE
    }

    @TypeConverter
    fun fromReportStatus(value: ReportStatus): String = value.name

    @TypeConverter
    fun toReportStatus(value: String): ReportStatus = try {
        ReportStatus.valueOf(value)
    } catch (e: Exception) {
        ReportStatus.EN_ATTENTE
    }
}
