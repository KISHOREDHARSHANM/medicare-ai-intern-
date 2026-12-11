package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)
}

@Dao
interface AssessmentDao {
    @Query("SELECT * FROM assessments WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAssessmentsForUser(userId: String): Flow<List<AssessmentEntity>>

    @Query("SELECT * FROM assessments WHERE userId = :userId AND id = :assessmentId LIMIT 1")
    fun observeAssessmentById(userId: String, assessmentId: String): Flow<AssessmentEntity?>

    @Query("SELECT * FROM assessments WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getAssessmentsForUserOnce(userId: String): List<AssessmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: AssessmentEntity)

    @Query("DELETE FROM assessments WHERE userId = :userId AND id = :assessmentId")
    suspend fun deleteAssessment(userId: String, assessmentId: String)

    @Query("DELETE FROM assessments WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}
