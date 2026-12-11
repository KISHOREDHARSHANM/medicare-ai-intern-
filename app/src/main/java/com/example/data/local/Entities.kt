package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val fullName: String = "",
    val age: Int? = null,
    val gender: String = "Prefer not to say",
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val knownConditions: String = "",
    val consentGiven: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val securityQuestion: String = "What is your mother's maiden name or a memorable recovery phrase?",
    val securityAnswerHash: String = "",
    val securityAnswerSalt: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "assessments",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "createdAt"])]
)
data class AssessmentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // "DIABETES" or "HEART_DISEASE"
    val riskCategory: String,
    val probability: Double? = null, // Null when ML backend is not connected / Demo Mode
    val isDemoMode: Boolean = false,
    val modelName: String,
    val datasetName: String,
    val testRocAuc: Double? = null,
    val inputsJson: String,
    val summaryText: String,
    val recommendationsJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
