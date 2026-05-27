package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = AppRepository(db.appDao)

    // Reactive State streams from Room DB
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGrades: StateFlow<List<GradeEntity>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allComplaints: StateFlow<List<ComplaintEntity>> = repository.allComplaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently logged-in session state
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Screen State: "welcome", "login", "signup", "admin_dashboard", "instructor_dashboard", "participant_dashboard"
    private val _currentScreen = MutableStateFlow("welcome")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Temporary screen tracking for going back
    private val screenHistory = mutableListOf<String>()

    fun navigateTo(screen: String) {
        screenHistory.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack() {
        if (screenHistory.isNotEmpty()) {
            _currentScreen.value = screenHistory.removeAt(screenHistory.size - 1)
        } else {
            _currentScreen.value = "welcome"
        }
    }

    // --- Form States for UI ---
    // Login Form State
    var loginEmail = MutableStateFlow("")
    var loginPassword = MutableStateFlow("")
    var loginErrorMessage = MutableStateFlow<String?>(null)

    // Signup Form State
    var signupFirstName = MutableStateFlow("")
    var signupLastName = MutableStateFlow("")
    var signupEmail = MutableStateFlow("")
    var signupAuthorizedId = MutableStateFlow("")
    var signupPassword = MutableStateFlow("")
    var signupSelectedRole = MutableStateFlow("PARTICIPANT") // "PARTICIPANT" or "INSTRUCTOR"
    var signupSuccessMessage = MutableStateFlow<String?>(null)
    var signupErrorMessage = MutableStateFlow<String?>(null)

    // Payment Form State
    var paymentRef = MutableStateFlow("")
    var paymentAmount = MutableStateFlow("")
    var paymentBank = MutableStateFlow("")
    var paymentComments = MutableStateFlow("")
    var paymentSuccessMessage = MutableStateFlow<String?>(null)
    var paymentErrorMessage = MutableStateFlow<String?>(null)

    // Grading Form State
    var gradeSelectedParticipantEmail = MutableStateFlow("")
    var gradeSubject = MutableStateFlow("")
    var gradeScore = MutableStateFlow("")
    var gradeComments = MutableStateFlow("")
    var gradeSuccessMessage = MutableStateFlow<String?>(null)
    var gradeErrorMessage = MutableStateFlow<String?>(null)

    // Admin Permit Access Form State (Instructors)
    var adminPermitFirstName = MutableStateFlow("")
    var adminPermitLastName = MutableStateFlow("")
    var adminPermitEmail = MutableStateFlow("")
    var adminPermitId = MutableStateFlow("")
    var adminPermitSuccessMessage = MutableStateFlow<String?>(null)
    var adminPermitErrorMessage = MutableStateFlow<String?>(null)

    // Complaint Form State
    var complaintTargetName = MutableStateFlow("")
    var complaintType = MutableStateFlow("")
    var complaintWhenHappened = MutableStateFlow("")
    var complaintInstructorOnDuty = MutableStateFlow("")
    var complaintSuccessMessage = MutableStateFlow<String?>(null)
    var complaintErrorMessage = MutableStateFlow<String?>(null)

    // Mail Form State
    var mailTo = MutableStateFlow("")
    var mailSubject = MutableStateFlow("")
    var mailBody = MutableStateFlow("")
    var mailAttachedFileName = MutableStateFlow("informe_rescate_911.pdf")
    var mailAttachedFileType = MutableStateFlow("DOCUMENT") // "DOCUMENT", "PHOTO", "VIDEO"
    var mailAttachedFileSize = MutableStateFlow("2.4 MB")
    var isSendingMail = MutableStateFlow(false)
    var sendMailStatusText = MutableStateFlow("")
    var sendMailProgress = MutableStateFlow(0f)
    var mailSuccessMessage = MutableStateFlow<String?>(null)

    // User specific reactive flows
    val currentUsersSentFiles: StateFlow<List<SentFileEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getSentFilesBySender(user.email) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUsersGrades: StateFlow<List<GradeEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getGradesByParticipant(user.email) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUsersPayments: StateFlow<List<PaymentEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getPaymentsByUser(user.email) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Authentication Actions ---

    fun login(roleConstraint: String? = null) {
        val emailValue = loginEmail.value.trim()
        val pwdValue = loginPassword.value

        loginErrorMessage.value = null

        if (emailValue.isEmpty() || pwdValue.isEmpty()) {
            loginErrorMessage.value = "Por favor, complete todos los campos."
            return
        }

        viewModelScope.launch {
            // First check if it's the requested general Admin login
            if (emailValue.lowercase() == "s.o.sliferescue1@gmail.com" && pwdValue == "V31259658") {
                // Ensure Admin user entity exists
                val adminUser = repository.getUserByEmail(emailValue.lowercase())
                val verifiedAdmin = if (adminUser == null) {
                    val freshAdmin = UserEntity(
                        email = emailValue.lowercase(),
                        firstName = "Admin",
                        lastName = "Life Rescue",
                        authorizedId = "SOS-ADMIN-911",
                        password = pwdValue,
                        role = "ADMIN",
                        isApproved = true
                    )
                    repository.insertUser(freshAdmin)
                    freshAdmin
                } else adminUser

                _currentUser.value = verifiedAdmin
                navigateTo("admin_dashboard")
                clearLoginFields()
                return@launch
            }

            // Normal user login check
            val user = repository.getUserByEmail(emailValue.lowercase())
            if (user == null) {
                loginErrorMessage.value = "Correo electrónico no registrado."
                return@launch
            }

            if (user.password != pwdValue) {
                loginErrorMessage.value = "Contraseña incorrecta."
                return@launch
            }

            // Check if login requires Instructor credentials
            if (roleConstraint == "INSTRUCTOR" && user.role != "INSTRUCTOR") {
                loginErrorMessage.value = "Este formulario es exclusivo para instructores."
                return@launch
            }

            if (user.role == "ADMIN") {
                _currentUser.value = user
                navigateTo("admin_dashboard")
                clearLoginFields()
                return@launch
            }

            // Verify they are approved by Admin
            if (!user.isApproved) {
                loginErrorMessage.value = "Su cuenta está pendiente de aprobación por el Administrador."
                return@launch
            }

            // Route based on role
            _currentUser.value = user
            if (user.role == "INSTRUCTOR") {
                navigateTo("instructor_dashboard")
            } else {
                navigateTo("participant_dashboard")
            }
            clearLoginFields()
        }
    }

    fun loginAsInstructorWithID(email: String, authId: String) {
        loginErrorMessage.value = null
        if (email.trim().isEmpty() || authId.trim().isEmpty()) {
            loginErrorMessage.value = "Por favor ingrese su correo e ID Autorizado."
            return
        }

        viewModelScope.launch {
            val user = repository.getUserByEmail(email.trim().lowercase())
            if (user == null) {
                loginErrorMessage.value = "Instructor no registrado."
                return@launch
            }

            if (user.role != "INSTRUCTOR") {
                loginErrorMessage.value = "El usuario no es un Instructor."
                return@launch
            }

            if (user.authorizedId != authId.trim()) {
                loginErrorMessage.value = "El ID Autorizado presentado no coincide."
                return@launch
            }

            if (!user.isApproved) {
                loginErrorMessage.value = "Su acceso como Instructor aún no ha sido aprobado por el Admin."
                return@launch
            }

            _currentUser.value = user
            navigateTo("instructor_dashboard")
            clearLoginFields()
        }
    }

    fun registerUser() {
        val fName = signupFirstName.value.trim()
        val lName = signupLastName.value.trim()
        val emailValue = signupEmail.value.trim().lowercase()
        val authId = signupAuthorizedId.value.trim()
        val pwd = signupPassword.value
        val role = signupSelectedRole.value

        signupSuccessMessage.value = null
        signupErrorMessage.value = null

        if (fName.isEmpty() || lName.isEmpty() || emailValue.isEmpty() || authId.isEmpty() || pwd.isEmpty()) {
            signupErrorMessage.value = "Por favor complete todos los campos requeridos."
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByEmail(emailValue)
            if (existing != null) {
                signupErrorMessage.value = "Este correo electrónico ya está registrado."
                return@launch
            }

            val newUser = UserEntity(
                email = emailValue,
                firstName = fName,
                lastName = lName,
                authorizedId = authId,
                password = pwd,
                role = role,
                isApproved = false // Pending approval by Admin!
            )

            repository.insertUser(newUser)
            signupSuccessMessage.value = "¡Usuario registrado! Pendiente de aprobación por el Administrador."
            clearSignupFields()
        }
    }

    fun logout() {
        _currentUser.value = null
        navigateTo("welcome")
        clearLoginFields()
    }

    private fun clearLoginFields() {
        loginEmail.value = ""
        loginPassword.value = ""
        loginErrorMessage.value = null
    }

    private fun clearSignupFields() {
        signupFirstName.value = ""
        signupLastName.value = ""
        signupEmail.value = ""
        signupAuthorizedId.value = ""
        signupPassword.value = ""
    }

    // --- Admin Dashboard Actions ---

    fun approveUser(user: UserEntity) {
        viewModelScope.launch {
            val updatedUser = user.copy(isApproved = true)
            repository.updateUser(updatedUser)
        }
    }

    fun suspendUser(user: UserEntity) {
        viewModelScope.launch {
            val updatedUser = user.copy(isApproved = false)
            repository.updateUser(updatedUser)
        }
    }

    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }

    fun deleteGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.deleteGrade(grade)
        }
    }

    fun approvePayment(payment: PaymentEntity) {
        viewModelScope.launch {
            val updated = payment.copy(status = "APPROVED")
            repository.updatePayment(updated)
        }
    }

    // --- Admin Permit Access for Instructors ---
    fun permitInstructorAccess() {
        val fName = adminPermitFirstName.value.trim()
        val lName = adminPermitLastName.value.trim()
        val emailVal = adminPermitEmail.value.trim().lowercase()
        val authId = adminPermitId.value.trim()

        adminPermitSuccessMessage.value = null
        adminPermitErrorMessage.value = null

        if (fName.isEmpty() || lName.isEmpty() || emailVal.isEmpty() || authId.isEmpty()) {
            adminPermitErrorMessage.value = "Por favor complete todos los campos de acceso."
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByEmail(emailVal)
            if (existing != null) {
                adminPermitErrorMessage.value = "Este correo electrónico ya está registrado."
                return@launch
            }

            val newInstructor = UserEntity(
                email = emailVal,
                firstName = fName,
                lastName = lName,
                authorizedId = authId,
                password = authId, // Default password set to authorization ID
                role = "INSTRUCTOR",
                isApproved = true // Admin-instantiated constructors are immediately pre-approved
            )

            repository.insertUser(newInstructor)
            adminPermitSuccessMessage.value = "¡Acceso permitido con éxito! Se registró al instructor $fName $lName."
            
            // Reset state
            adminPermitFirstName.value = ""
            adminPermitLastName.value = ""
            adminPermitEmail.value = ""
            adminPermitId.value = ""
        }
    }

    // --- Complaints Actions ---
    fun submitComplaint() {
        val target = complaintTargetName.value.trim()
        val typeVal = complaintType.value.trim()
        val whenVal = complaintWhenHappened.value.trim()
        val dutyInstructor = complaintInstructorOnDuty.value.trim()
        val submitter = _currentUser.value?.email ?: "anónimo"

        complaintSuccessMessage.value = null
        complaintErrorMessage.value = null

        if (target.isEmpty() || typeVal.isEmpty() || whenVal.isEmpty() || dutyInstructor.isEmpty()) {
            complaintErrorMessage.value = "Por favor complete todos los campos de la queja."
            return
        }

        viewModelScope.launch {
            val complaint = ComplaintEntity(
                submitterEmail = submitter,
                targetName = target,
                complaintType = typeVal,
                whenHappened = whenVal,
                instructorOnDuty = dutyInstructor
            )
            repository.insertComplaint(complaint)
            complaintSuccessMessage.value = "Su reporte de queja ha sido registrado con éxito."

            // Reset fields
            complaintTargetName.value = ""
            complaintType.value = ""
            complaintWhenHappened.value = ""
            complaintInstructorOnDuty.value = ""
        }
    }

    fun removeComplaint(complaint: ComplaintEntity) {
        viewModelScope.launch {
            repository.deleteComplaint(complaint)
        }
    }

    // --- Payment Reference Actions ---

    fun submitPayment() {
        val user = _currentUser.value ?: return
        val ref = paymentRef.value.trim()
        val amountStr = paymentAmount.value.trim()
        var bank = paymentBank.value.trim()
        val comment = paymentComments.value.trim()

        paymentSuccessMessage.value = null
        paymentErrorMessage.value = null

        if (ref.isEmpty() || amountStr.isEmpty() || bank.isEmpty()) {
            paymentErrorMessage.value = "La referencia, el monto y el banco son obligatorios."
            return
        }

        val parsedAmount = amountStr.toDoubleOrNull()
        if (parsedAmount == null || parsedAmount <= 0) {
            paymentErrorMessage.value = "Ingrese un monto numérico válido mayor a cero."
            return
        }

        viewModelScope.launch {
            val newPayment = PaymentEntity(
                userEmail = user.email,
                referenceNumber = ref,
                amount = parsedAmount,
                bankName = bank,
                comments = comment,
                status = "PENDING"
            )
            repository.insertPayment(newPayment)
            paymentSuccessMessage.value = "Referencia de pago registrada con éxito."
            paymentRef.value = ""
            paymentAmount.value = ""
            paymentBank.value = ""
            paymentComments.value = ""
        }
    }

    // --- Grading Actions (Instructors) ---

    fun submitGrade() {
        val instructor = _currentUser.value ?: return
        val participantEmailValue = gradeSelectedParticipantEmail.value.trim()
        val subjectValue = gradeSubject.value.trim()
        val scoreValueStr = gradeScore.value.trim()
        val commentsValue = gradeComments.value.trim()

        gradeSuccessMessage.value = null
        gradeErrorMessage.value = null

        if (participantEmailValue.isEmpty() || subjectValue.isEmpty() || scoreValueStr.isEmpty()) {
            gradeErrorMessage.value = "Por favor complete el participante, materia y calificación."
            return
        }

        val parsedScore = scoreValueStr.toDoubleOrNull()
        if (parsedScore == null || parsedScore < 0 || parsedScore > 100) {
            gradeErrorMessage.value = "Calificación debe ser un número entre 0 y 100."
            return
        }

        viewModelScope.launch {
            val newGrade = GradeEntity(
                participantEmail = participantEmailValue,
                instructorEmail = instructor.email,
                subject = subjectValue,
                score = parsedScore,
                comments = commentsValue
            )
            repository.insertGrade(newGrade)
            gradeSuccessMessage.value = "Calificación subida con éxito para $participantEmailValue."
            gradeSubject.value = ""
            gradeScore.value = ""
            gradeComments.value = ""
        }
    }

    // --- Mail Sending Sim Action (Participants) ---

    fun sendMailSimulator() {
        val user = _currentUser.value ?: return
        val dest = mailTo.value.trim()
        val subj = mailSubject.value.trim()
        val bodyText = mailBody.value.trim()
        val fn = mailAttachedFileName.value
        val ft = mailAttachedFileType.value
        val fs = mailAttachedFileSize.value

        mailSuccessMessage.value = null

        if (dest.isEmpty() || subj.isEmpty() || bodyText.isEmpty()) {
            return
        }

        viewModelScope.launch {
            isSendingMail.value = true
            sendMailProgress.value = 0.0f
            
            // Phase 1
            sendMailStatusText.value = "Iniciando sesión segura en SMTP con su contraseña..."
            kotlinx.coroutines.delay(1000)
            sendMailProgress.value = 0.25f

            // Phase 2
            sendMailStatusText.value = "Autenticidad comprobada. Resolviendo servidor de correo..."
            kotlinx.coroutines.delay(1200)
            sendMailProgress.value = 0.5f

            // Phase 3
            sendMailStatusText.value = "Cargando archivo adjunto $fn ($fs)..."
            kotlinx.coroutines.delay(1000)
            sendMailProgress.value = 0.75f

            // Phase 4
            sendMailStatusText.value = "Enviando paquete cifrado de documentos de emergencia..."
            kotlinx.coroutines.delay(800)
            sendMailProgress.value = 1.0f

            // Insert into local log
            val sentFile = SentFileEntity(
                senderEmail = user.email,
                recipientEmail = dest,
                subject = subj,
                body = bodyText,
                fileName = fn,
                fileSize = fs,
                fileType = ft
            )
            repository.insertSentFile(sentFile)

            isSendingMail.value = false
            mailSuccessMessage.value = "¡Correo enviado con éxito! Documentos y archivos transferidos."

            // Reset fields
            mailTo.value = ""
            mailSubject.value = ""
            mailBody.value = ""
        }
    }
}
