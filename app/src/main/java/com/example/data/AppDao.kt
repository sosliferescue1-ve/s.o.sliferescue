package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Users Queries ---
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun getUserByEmailFlow(email: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE role = :role ORDER BY firstName ASC")
    fun getUsersByRoleFlow(role: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)


    // --- Payments Queries ---
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPaymentsFlow(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE userEmail = :userEmail ORDER BY timestamp DESC")
    fun getPaymentsByUserFlow(userEmail: String): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Update
    suspend fun updatePayment(payment: PaymentEntity)


    // --- Grades Queries ---
    @Query("SELECT * FROM grades ORDER BY timestamp DESC")
    fun getAllGradesFlow(): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades WHERE participantEmail = :participantEmail ORDER BY timestamp DESC")
    fun getGradesByParticipantFlow(participantEmail: String): Flow<List<GradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: GradeEntity)

    @Delete
    suspend fun deleteGrade(grade: GradeEntity)


    // --- Sent Files Queries ---
    @Query("SELECT * FROM sent_files WHERE senderEmail = :senderEmail ORDER BY timestamp DESC")
    fun getSentFilesBySenderFlow(senderEmail: String): Flow<List<SentFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentFile(file: SentFileEntity)

    // --- Complaints Queries ---
    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun getAllComplaintsFlow(): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Delete
    suspend fun deleteComplaint(complaint: ComplaintEntity)
}
