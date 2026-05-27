package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {

    // Users
    val allUsers: Flow<List<UserEntity>> = appDao.getAllUsersFlow()
    
    suspend fun getUserByEmail(email: String): UserEntity? {
        return appDao.getUserByEmail(email)
    }

    fun getUserByEmailFlow(email: String): Flow<UserEntity?> {
        return appDao.getUserByEmailFlow(email)
    }

    fun getUsersByRole(role: String): Flow<List<UserEntity>> {
        return appDao.getUsersByRoleFlow(role)
    }

    suspend fun insertUser(user: UserEntity) {
        appDao.insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) {
        appDao.updateUser(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        appDao.deleteUser(user)
    }

    // Payments
    val allPayments: Flow<List<PaymentEntity>> = appDao.getAllPaymentsFlow()

    fun getPaymentsByUser(userEmail: String): Flow<List<PaymentEntity>> {
        return appDao.getPaymentsByUserFlow(userEmail)
    }

    suspend fun insertPayment(payment: PaymentEntity) {
        appDao.insertPayment(payment)
    }

    suspend fun updatePayment(payment: PaymentEntity) {
        appDao.updatePayment(payment)
    }

    // Grades
    val allGrades: Flow<List<GradeEntity>> = appDao.getAllGradesFlow()

    fun getGradesByParticipant(participantEmail: String): Flow<List<GradeEntity>> {
        return appDao.getGradesByParticipantFlow(participantEmail)
    }

    suspend fun insertGrade(grade: GradeEntity) {
        appDao.insertGrade(grade)
    }

    suspend fun deleteGrade(grade: GradeEntity) {
        appDao.deleteGrade(grade)
    }

    // Sent Files
    fun getSentFilesBySender(senderEmail: String): Flow<List<SentFileEntity>> {
        return appDao.getSentFilesBySenderFlow(senderEmail)
    }

    suspend fun insertSentFile(file: SentFileEntity) {
        appDao.insertSentFile(file)
    }

    // Complaints
    val allComplaints: Flow<List<ComplaintEntity>> = appDao.getAllComplaintsFlow()

    suspend fun insertComplaint(complaint: ComplaintEntity) {
        appDao.insertComplaint(complaint)
    }

    suspend fun deleteComplaint(complaint: ComplaintEntity) {
        appDao.deleteComplaint(complaint)
    }
}
