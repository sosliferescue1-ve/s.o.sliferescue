package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

val OnRescueSurface: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurface

val OnRescueBackground: Color
    @Composable
    get() = MaterialTheme.colorScheme.onBackground

val RescueSurface: Color
    @Composable
    get() = MaterialTheme.colorScheme.surface

val RescueSurfaceVariant: Color
    @Composable
    get() = MaterialTheme.colorScheme.surfaceVariant

val OnRescueSurfaceSubtle: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.66f)

val OnRescueBackgroundSubtle: Color
    @Composable
    get() = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.66f)

@Composable
fun rescueTextFieldColors(
    focusedBorderThemeColor: Color = RescueCyan,
    unfocusedBorderThemeColor: Color = Color.Gray,
    disabledBorderThemeColor: Color = Color.DarkGray
) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedLabelColor = focusedBorderThemeColor,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
    focusedBorderColor = focusedBorderThemeColor,
    unfocusedBorderColor = unfocusedBorderThemeColor,
    disabledBorderColor = disabledBorderThemeColor,
    focusedLeadingIconColor = focusedBorderThemeColor,
    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    focusedTrailingIconColor = focusedBorderThemeColor,
    unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
    cursorColor = focusedBorderThemeColor
)

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppNavigator(viewModel: AppViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                slideInHorizontally { width -> width } + fadeIn() with
                slideOutHorizontally { width -> -width } + fadeOut()
            }
        ) { screen ->
            when (screen) {
                "welcome" -> WelcomeScreen(viewModel)
                "login_participant" -> LoginParticipantScreen(viewModel)
                "login_admin" -> LoginAdminScreen(viewModel)
                "login_instructor" -> LoginInstructorScreen(viewModel)
                "signup" -> SignupScreen(viewModel)
                "admin_dashboard" -> AdminDashboardScreen(viewModel)
                "instructor_dashboard" -> InstructorDashboardScreen(viewModel)
                "participant_dashboard" -> ParticipantDashboardScreen(viewModel)
                else -> WelcomeScreen(viewModel)
            }
        }
    }
}

// --- Graphical Header Branding & Shield Drawing ---
@Composable
fun AppLogoBranding() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(90.dp)
                .drawBehind {
                    // Draw custom Rescue Red circular soft glowing shield
                    drawCircle(
                        color = RescueRed,
                        radius = size.width / 2.2f,
                        alpha = 0.95f
                    )
                    // Draw outer border ring representing emergency service coordination
                    drawCircle(
                        color = Color(0xFF00B4D8),
                        radius = size.width / 2.0f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                    )
                }
        ) {
            Icon(
                imageVector = Icons.Filled.HealthAndSafety,
                contentDescription = "SOS Rescue Logo",
                tint = Color.White,
                modifier = Modifier.size(54.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "S.O.S LIFE RESCUE",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.SansSerif
            ),
            color = RescueRedLight,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "SISTEMA INTEGRAL DE DESPACHO Y CONTROL DE CALIFICACIONES",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = RescueCyan,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
        )
    }
}

// --- 1. Welcome Screen (with Admin & Instructor quick gates in top right) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(viewModel: AppViewModel) {
    var showQuickAccessMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    Box {
                        IconButton(
                            onClick = { showQuickAccessMenu = true },
                            modifier = Modifier.testTag("staff_access_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Acceso Personal",
                                tint = RescueCyan,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showQuickAccessMenu,
                            onDismissRequest = { showQuickAccessMenu = false },
                            modifier = Modifier.background(RescueSurfaceVariant)
                        ) {
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Security, contentDescription = "Admin", tint = RescueRedLight)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Iniciar como Admin", color = OnRescueSurface)
                                    }
                                },
                                onClick = {
                                    showQuickAccessMenu = false
                                    viewModel.navigateTo("login_admin")
                                }
                            )
                            Divider(color = Color.DarkGray)
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.School, contentDescription = "Instructor", tint = RescueCyan)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Iniciar como Instructor", color = OnRescueSurface)
                                    }
                                },
                                onClick = {
                                    showQuickAccessMenu = false
                                    viewModel.navigateTo("login_instructor")
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AppLogoBranding()
                
                Spacer(modifier = Modifier.height(40.dp))
                
                // Greeting Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = RescueSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Portal de Participantes",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = OnRescueSurface,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Text(
                            text = "Acceda para enviar informes, actas de rescate, adjuntar fotos/videos y consultar sus calificaciones certificadas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnRescueBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                        
                        Button(
                            onClick = { viewModel.navigateTo("login_participant") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("go_to_login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = RescueRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("INICIAR SESIÓN", fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp)
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        OutlinedButton(
                            onClick = { viewModel.navigateTo("signup") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("go_to_signup_button"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RescueCyan),
                            border = BorderStroke(1.5.dp, RescueCyan),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("CREAR NUEVA CUENTA", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(30.dp))
                
                // Footer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Secure Encryption",
                        tint = RescueCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Conexión Encriptada SMTP segura",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle
                    )
                }
            }
        }
    }
}

// --- 2. Login Participant Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginParticipantScreen(viewModel: AppViewModel) {
    val email by viewModel.loginEmail.collectAsState()
    val password by viewModel.loginPassword.collectAsState()
    val error by viewModel.loginErrorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Iniciar Sesión", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppLogoBranding()
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Portal de Clientes",
                style = MaterialTheme.typography.titleMedium,
                color = RescueCyan,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = { viewModel.loginEmail.value = it },
                        label = { Text("Correo Electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "Correo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("login_email_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.loginPassword.value = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("login_password_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.login() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueRed)
                    ) {
                        Text("Ingresar", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { viewModel.navigateTo("signup") }) {
                Text("¿No tiene cuenta? Crear nuevo usuario aquí", color = RescueCyan)
            }
        }
    }
}

// --- 3. Login Admin Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginAdminScreen(viewModel: AppViewModel) {
    val email by viewModel.loginEmail.collectAsState()
    val password by viewModel.loginPassword.collectAsState()
    val error by viewModel.loginErrorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administrador SOS", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "Shield Guard",
                tint = RescueRedLight,
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 12.dp)
            )
            
            Text(
                text = "INICIAR SESIÓN COMO ADMIN",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnRescueSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Su cuenta de administración central permite autorizar accesos y revisar pagos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { viewModel.loginEmail.value = it },
                        label = { Text("Correo del Admin") },
                        leadingIcon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = rescueTextFieldColors(RescueRed),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.loginPassword.value = it },
                        label = { Text("Contraseña de Seguridad") },
                        leadingIcon = { Icon(Icons.Filled.VpnKey, contentDescription = "Clave") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = rescueTextFieldColors(RescueRed),
                        singleLine = true
                    )

                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.login() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueRed)
                    ) {
                        Text("Verificar Credenciales Admin", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// --- 4. Login Instructor Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginInstructorScreen(viewModel: AppViewModel) {
    val email by viewModel.loginEmail.collectAsState()
    val authId by viewModel.signupAuthorizedId.collectAsState() // repurpose authId
    val error by viewModel.loginErrorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Instructor SOS", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.School,
                contentDescription = "School Logo",
                tint = RescueCyan,
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 12.dp)
            )
            
            Text(
                text = "INICIAR COMO INSTRUCTOR",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnRescueSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Ingrese su correo y su ID Autorizado para ingresar notas y recibir comprobantes de pago de alumnos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { viewModel.loginEmail.value = it },
                        label = { Text("Correo Instructor") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = authId,
                        onValueChange = { viewModel.signupAuthorizedId.value = it },
                        label = { Text("ID Autorizado") },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = "ID Badge") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        placeholder = { Text("Ej: SOS-INST-001") },
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.loginAsInstructorWithID(email, authId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueRed)
                    ) {
                        Text("Iniciar Sesión de Instructor", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// --- 5. Signup / Crear Nuevo Usuario Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(viewModel: AppViewModel) {
    val firstName by viewModel.signupFirstName.collectAsState()
    val lastName by viewModel.signupLastName.collectAsState()
    val email by viewModel.signupEmail.collectAsState()
    val authorizedId by viewModel.signupAuthorizedId.collectAsState()
    val password by viewModel.signupPassword.collectAsState()
    val role by viewModel.signupSelectedRole.collectAsState()
    
    val successMsg by viewModel.signupSuccessMessage.collectAsState()
    val errorMsg by viewModel.signupErrorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Nuevo Usuario", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "FORMULARIO DE ALTA INDUSTRIAL SOS",
                style = MaterialTheme.typography.labelLarge,
                color = RescueCyan,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                               OutlinedTextField(
                        value = firstName,
                        onValueChange = { viewModel.signupFirstName.value = it },
                        label = { Text("Nombre") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "Nombre") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("signup_firstname_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { viewModel.signupLastName.value = it },
                        label = { Text("Apellido") },
                        leadingIcon = { Icon(Icons.Filled.PersonOutline, contentDescription = "Apellido") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("signup_lastname_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { viewModel.signupEmail.value = it },
                        label = { Text("Correo Electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("signup_email_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    OutlinedTextField(
                        value = authorizedId,
                        onValueChange = { viewModel.signupAuthorizedId.value = it },
                        label = { Text("ID Autorizado") },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = "ID Badge") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("signup_authid_input"),
                        placeholder = { Text("Ej: SOS-CORP-911") },
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.signupPassword.value = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Clave") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("signup_password_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    Text(
                        text = "Rol Solicitado:",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.signupSelectedRole.value = "PARTICIPANT" },
                            shape = RoundedCornerShape(8.dp),
                            color = if (role == "PARTICIPANT") RescueRed.copy(alpha = 0.3f) else RescueSurfaceVariant,
                            border = BorderStroke(
                                1.5.dp, 
                                if (role == "PARTICIPANT") RescueRed else Color.Transparent
                            )
                        ) {
                            Text(
                                "Participante",
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center,
                                color = OnRescueSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.signupSelectedRole.value = "INSTRUCTOR" },
                            shape = RoundedCornerShape(8.dp),
                            color = if (role == "INSTRUCTOR") RescueCyan.copy(alpha = 0.3f) else RescueSurfaceVariant,
                            border = BorderStroke(
                                1.5.dp, 
                                if (role == "INSTRUCTOR") RescueCyan else Color.Transparent
                            )
                        ) {
                            Text(
                                "Instructor",
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center,
                                color = OnRescueSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    successMsg?.let {
                        Text(
                            text = it,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    errorMsg?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.registerUser() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("signup_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueRed)
                    ) {
                        Text("Registrar Nueva Solicitud", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// --- 6. Admin Dashboard Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: AppViewModel) {
    val users by viewModel.allUsers.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val adminSession by viewModel.currentUser.collectAsState()

    var activeTab by remember { mutableStateOf("permit") } // Default to "permit" (permitir acceso a) as requested

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panel Admin", fontWeight = FontWeight.Black)
                        Text(
                            "Usuario: ${adminSession?.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RescueCyan
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar Sesión", tint = RescueRedLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Selector
            ScrollableTabRow(
                selectedTabIndex = when (activeTab) {
                    "permit" -> 0
                    "access" -> 1
                    "payments" -> 2
                    "grades" -> 3
                    "complaints" -> 4
                    else -> 0
                },
                containerColor = RescueSurface,
                contentColor = RescueCyan,
                edgePadding = 16.dp
            ) {
                Tab(
                    selected = activeTab == "permit",
                    onClick = { activeTab = "permit" },
                    text = { Text("Permitir Acceso", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == "access",
                    onClick = { activeTab = "access" },
                    text = { Text("Controles de Acceso", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.ManageAccounts, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == "payments",
                    onClick = { activeTab = "payments" },
                    text = { Text("Referencias de Pagos", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == "grades",
                    onClick = { activeTab = "grades" },
                    text = { Text("Notas", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.Star, contentDescription = null) }
                )
                Tab(
                    selected = activeTab == "complaints",
                    onClick = { activeTab = "complaints" },
                    text = { Text("Quejas", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.Warning, contentDescription = null) }
                )
            }

            when (activeTab) {
                "permit" -> {
                    AdminPermitAccessTab(viewModel)
                }
                "access" -> {
                    // Access Approval Tab
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val filteredUsers = users.filter { it.role != "ADMIN" }

                        if (filteredUsers.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No hay registros de instructores o alumnos todavía.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        items(filteredUsers) { user ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = RescueSurface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                "${user.firstName} ${user.lastName}",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnRescueSurface
                                            )
                                            Text("Correo: ${user.email}", style = MaterialTheme.typography.bodySmall, color = OnRescueSurfaceSubtle)
                                            Text("ID Autorizado: ${user.authorizedId}", style = MaterialTheme.typography.bodySmall, color = RescueCyan)
                                        }

                                        // Role Tag
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (user.role == "INSTRUCTOR") RescueCyan.copy(alpha = 0.2f) else RescueRed.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = if (user.role == "INSTRUCTOR") "Instructor" else "Participante",
                                                color = if (user.role == "INSTRUCTOR") RescueCyan else RescueRedLight,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (user.isApproved) Icons.Filled.CheckCircle else Icons.Filled.Error,
                                                contentDescription = null,
                                                tint = if (user.isApproved) Color(0xFF4CAF50) else RescueOrange,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (user.isApproved) "Aprobado" else "Pendiente de Aprobación",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (user.isApproved) Color(0xFF4CAF50) else RescueOrange
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (!user.isApproved) {
                                                Button(
                                                    onClick = { viewModel.approveUser(user) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Aprobar Acceso", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            } else {
                                                OutlinedButton(
                                                    onClick = { viewModel.suspendUser(user) },
                                                    border = BorderStroke(1.dp, RescueOrange),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Suspender", color = RescueOrange, fontSize = 12.sp)
                                                }
                                            }

                                            IconButton(onClick = { viewModel.deleteUser(user) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = RescueRedLight)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "payments" -> {
                    // Payments Receiving Tab
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (payments.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "No hay referencias de pago registradas por el momento.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        items(payments) { p ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = RescueSurface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column {
                                            Text("Pago de: ${p.userEmail}", fontWeight = FontWeight.Bold, color = OnRescueSurface)
                                            Text("Banco: ${p.bankName}", style = MaterialTheme.typography.bodySmall, color = OnRescueSurfaceSubtle)
                                            Text("Ref #: ${p.referenceNumber}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, color = RescueCyan)
                                            Text("Fecha: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(p.timestamp)}", style = MaterialTheme.typography.bodySmall, color = OnRescueSurfaceSubtle)
                                        }

                                        Text(
                                            "$${p.amount}",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                            color = RescueRedLight
                                        )
                                    }

                                    if (p.comments.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = RescueSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "Comentario: ${p.comments}",
                                                modifier = Modifier.padding(8.dp),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnRescueBackground
                                            )
                                        }
                                    }

                                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (p.status == "APPROVED") Icons.Filled.CheckCircle else Icons.Filled.Pending,
                                                contentDescription = null,
                                                tint = if (p.status == "APPROVED") Color(0xFF4CAF50) else RescueOrange
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (p.status == "APPROVED") "Aprobado" else "Pendiente de Aprobación",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (p.status == "APPROVED") Color(0xFF4CAF50) else RescueOrange
                                            )
                                        }

                                        if (p.status != "APPROVED") {
                                            Button(
                                                onClick = { viewModel.approvePayment(p) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                            ) {
                                                Text("Aprobar Pago", fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "grades" -> {
                    AdminGradesTab(viewModel)
                }
                "complaints" -> {
                    AdminComplaintsTab(viewModel)
                }
            }
        }
    }
}

@Composable
fun AdminGradesTab(viewModel: AppViewModel) {
    val grades by viewModel.allGrades.collectAsState()
    var searchEmail by remember { mutableStateOf("") }

    val filteredGrades = grades.filter {
        searchEmail.isEmpty() || it.participantEmail.contains(searchEmail.trim(), ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "CALIFICACIONES / NOTAS DE PARTICIPANTES",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RescueCyan
                )
                Text(
                    text = "Consulte las notas registradas por los instructores.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnRescueSurfaceSubtle,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                // Search Bar
                OutlinedTextField(
                    value = searchEmail,
                    onValueChange = { searchEmail = it },
                    label = { Text("Buscar por Correo de Participante") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("admin_grades_search_input"),
                    singleLine = true,
                    colors = rescueTextFieldColors(RescueCyan)
                )
            }
        }

        if (filteredGrades.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron calificaciones registradas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filteredGrades) { grade ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Asunto: ${grade.subject}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnRescueSurface
                                )
                                Text(
                                    text = "Participante: ${grade.participantEmail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RescueCyan
                                )
                                Text(
                                    text = "Evaluador: ${grade.instructorEmail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnRescueSurfaceSubtle
                                )
                            }

                            // Score Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RescueRed.copy(alpha = 0.2f),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Text(
                                    text = "${grade.score} / ${grade.maxScore}",
                                    color = RescueRedLight,
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (grade.comments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RescueSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Comentarios: ${grade.comments}",
                                    modifier = Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnRescueBackground
                                )
                            }
                        }

                        Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Fecha: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(grade.timestamp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )

                            IconButton(onClick = { viewModel.deleteGrade(grade) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar Nota", tint = RescueRedLight)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminComplaintsTab(viewModel: AppViewModel) {
    val complaints by viewModel.allComplaints.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "REPORTE DE QUEJAS DE USUARIOS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RescueOrange
                )
                Text(
                    text = "Revise y gestione los reportes y quejas emitidos por los alumnos o participantes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnRescueSurfaceSubtle,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        if (complaints.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay quejas registradas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(complaints) { complaint ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Involucrado: ${complaint.targetName}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnRescueSurface
                                )
                                Text(
                                    text = "De: ${complaint.submitterEmail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RescueCyan
                                )
                            }
                            IconButton(onClick = { viewModel.removeComplaint(complaint) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar queja", tint = RescueRedLight)
                            }
                        }

                        Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row {
                                Text("Tipo de queja: ", fontWeight = FontWeight.Bold, color = OnRescueSurface, style = MaterialTheme.typography.bodySmall)
                                Text(complaint.complaintType, color = OnRescueSurfaceSubtle, style = MaterialTheme.typography.bodySmall)
                            }
                            Row {
                                Text("Cuándo sucedió: ", fontWeight = FontWeight.Bold, color = OnRescueSurface, style = MaterialTheme.typography.bodySmall)
                                Text(complaint.whenHappened, color = OnRescueSurfaceSubtle, style = MaterialTheme.typography.bodySmall)
                            }
                            Row {
                                Text("Instructor presente: ", fontWeight = FontWeight.Bold, color = OnRescueSurface, style = MaterialTheme.typography.bodySmall)
                                Text(complaint.instructorOnDuty, color = OnRescueSurfaceSubtle, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Fecha Reporte: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(complaint.timestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPermitAccessTab(viewModel: AppViewModel) {
    val fName by viewModel.adminPermitFirstName.collectAsState()
    val lName by viewModel.adminPermitLastName.collectAsState()
    val email by viewModel.adminPermitEmail.collectAsState()
    val authId by viewModel.adminPermitId.collectAsState()

    val successMsg by viewModel.adminPermitSuccessMessage.collectAsState()
    val errorMsg by viewModel.adminPermitErrorMessage.collectAsState()

    val users by viewModel.allUsers.collectAsState()
    val preApprovedInstructors = users.filter { it.role == "INSTRUCTOR" && it.isApproved }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "PERMITIR ACCESO A INSTRUCTORES",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = RescueCyan,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Text(
                        text = "Registre los datos de un instructor para autorizar su acceso inmediato. Podrán iniciar sesión en 'Iniciar como Instructor' con su Correo e ID.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = fName,
                        onValueChange = { viewModel.adminPermitFirstName.value = it },
                        label = { Text("Nombre") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "Nombre") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("admin_permit_first_name_input"),
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueCyan)
                    )

                    OutlinedTextField(
                        value = lName,
                        onValueChange = { viewModel.adminPermitLastName.value = it },
                        label = { Text("Apellido") },
                        leadingIcon = { Icon(Icons.Filled.PersonOutline, contentDescription = "Apellido") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("admin_permit_last_name_input"),
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueCyan)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { viewModel.adminPermitEmail.value = it },
                        label = { Text("Correo Electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "Correo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("admin_permit_email_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = rescueTextFieldColors(RescueCyan)
                    )

                    OutlinedTextField(
                        value = authId,
                        onValueChange = { viewModel.adminPermitId.value = it },
                        label = { Text("ID de Instructor Autorizado") },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = "ID Badge") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("admin_permit_id_input"),
                        placeholder = { Text("Ej: SOS-INST-001") },
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueCyan)
                    )

                    successMsg?.let {
                        Text(
                            text = it,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    errorMsg?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.permitInstructorAccess() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_permit_access_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueRed)
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Permitir Acceso", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        item {
            Text(
                text = "Instructores Autorizados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnRescueSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (preApprovedInstructors.isEmpty()) {
            item {
                Text(
                    text = "Aún no hay instructores registrados por el Admin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        } else {
            items(preApprovedInstructors) { instructor ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${instructor.firstName} ${instructor.lastName}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnRescueSurface
                                )
                                Text("Correo: ${instructor.email}", style = MaterialTheme.typography.bodySmall, color = OnRescueSurfaceSubtle)
                                Text("ID de Instructor: ${instructor.authorizedId}", style = MaterialTheme.typography.bodySmall, color = RescueCyan, fontWeight = FontWeight.Bold)
                            }

                            IconButton(onClick = { viewModel.deleteUser(instructor) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = RescueRedLight)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 7. Instructor Dashboard Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorDashboardScreen(viewModel: AppViewModel) {
    val users by viewModel.allUsers.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val instructorSession by viewModel.currentUser.collectAsState()

    var activeTab by remember { mutableStateOf("grades") } // "grades", "payments"

    // Form values
    val currentSelectedStudent by viewModel.gradeSelectedParticipantEmail.collectAsState()
    val targetSubject by viewModel.gradeSubject.collectAsState()
    val scoreValue by viewModel.gradeScore.collectAsState()
    val feedbackComments by viewModel.gradeComments.collectAsState()

    val gradeSuccess by viewModel.gradeSuccessMessage.collectAsState()
    val gradeErr by viewModel.gradeErrorMessage.collectAsState()

    val approvedParticipants = users.filter { it.role == "PARTICIPANT" && it.isApproved }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panel Instructores", fontWeight = FontWeight.Black)
                        Text(
                            "Instructor: ${instructorSession?.firstName} (${instructorSession?.email})",
                            style = MaterialTheme.typography.bodySmall,
                            color = RescueCyan
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar", tint = RescueRedLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = if (activeTab == "grades") 0 else 1,
                containerColor = RescueSurface,
                contentColor = RescueCyan
            ) {
                Tab(
                    selected = activeTab == "grades",
                    onClick = { activeTab = "grades" },
                    text = { Text("Registrar Calificaciones", fontWeight = FontWeight.Bold, color = if (activeTab == "grades") RescueCyan else Color.Gray) },
                    icon = { Icon(Icons.Filled.Grade, contentDescription = null, tint = if (activeTab == "grades") RescueCyan else Color.Gray) }
                )
                Tab(
                    selected = activeTab == "payments",
                    onClick = { activeTab = "payments" },
                    text = { Text("Ver Transacciones", fontWeight = FontWeight.Bold, color = if (activeTab == "payments") RescueCyan else Color.Gray) },
                    icon = { Icon(Icons.Filled.Payments, contentDescription = null, tint = if (activeTab == "payments") RescueCyan else Color.Gray) }
                )
            }

            if (activeTab == "grades") {
                // Grading interface
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = RescueSurface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "SUBIR CALIFICACIÓN DE PARTICIPANTE",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = RescueCyan,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // Simple student chooser
                                Text(
                                    "Seleccione Alumno Participante:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnRescueSurfaceSubtle,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                if (approvedParticipants.isEmpty()) {
                                    Text(
                                        "No hay participantes aprobados disponibles.",
                                        color = RescueOrange,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                } else {
                                    // Row container for selections
                                    var dropExpanded by remember { mutableStateOf(false) }
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { dropExpanded = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = RescueSurfaceVariant)
                                        ) {
                                            Text(
                                                text = if (currentSelectedStudent.isEmpty()) "Seleccionar Estudiante" else currentSelectedStudent,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = dropExpanded,
                                            onDismissRequest = { dropExpanded = false },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(RescueSurfaceVariant)
                                        ) {
                                            approvedParticipants.forEach { p ->
                                                DropdownMenuItem(
                                                    text = { Text("${p.firstName} ${p.lastName} (${p.email})", color = OnRescueSurface) },
                                                    onClick = {
                                                        viewModel.gradeSelectedParticipantEmail.value = p.email
                                                        dropExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = targetSubject,
                                    onValueChange = { viewModel.gradeSubject.value = it },
                                    label = { Text("Materia / Tema de Emergencia") },
                                    placeholder = { Text("Ej: Rescate Acuático, RCP Avanzado") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = rescueTextFieldColors(RescueCyan),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = scoreValue,
                                    onValueChange = { viewModel.gradeScore.value = it },
                                    label = { Text("Calificación (0 - 100)") },
                                    placeholder = { Text("Ej: 95") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = rescueTextFieldColors(RescueCyan),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = feedbackComments,
                                    onValueChange = { viewModel.gradeComments.value = it },
                                    label = { Text("Observaciones / Retroalimentación") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = rescueTextFieldColors(RescueCyan),
                                    maxLines = 3
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                gradeSuccess?.let {
                                    Text(
                                        it,
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }

                                gradeErr?.let {
                                    Text(
                                        it,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }

                                Button(
                                    onClick = { viewModel.submitGrade() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = RescueRed),
                                    enabled = currentSelectedStudent.isNotEmpty()
                                ) {
                                    Text("Guardar Nota Oficial", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            "Calificaciones Emitidas Recientemente",
                            fontWeight = FontWeight.Bold,
                            color = OnRescueSurface,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    val instructorGrades = allGrades.filter { it.instructorEmail == instructorSession?.email }
                    if (instructorGrades.isEmpty()) {
                        item {
                            Text(
                                "No ha dictado ninguna calificación todavía.",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        items(instructorGrades) { g ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = RescueSurfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Alumno: ${g.participantEmail}", fontWeight = FontWeight.Bold, color = OnRescueSurface)
                                        Text("Curso: ${g.subject}", style = MaterialTheme.typography.bodyMedium, color = RescueCyan)
                                        if (g.comments.isNotEmpty()) {
                                            Text(
                                                "Feedback: ${g.comments}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnRescueSurfaceSubtle
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = RescueRed,
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text(
                                            "${g.score}/${g.maxScore}",
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Payments overview for instructors
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "HISTORIAL GLOBAL DE PAGOS DE ALUMNOS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RescueCyan,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    if (payments.isEmpty()) {
                        item {
                            Text(
                                "Ningún pago presentado hasta el momento.",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        items(payments) { p ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = RescueSurface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(p.userEmail, fontWeight = FontWeight.Bold, color = OnRescueSurface)
                                            Text("Banco: ${p.bankName}", style = MaterialTheme.typography.bodySmall, color = OnRescueSurfaceSubtle)
                                            Text("Ref: ${p.referenceNumber}", style = MaterialTheme.typography.bodyMedium, color = RescueCyan)
                                        }
                                        Text(
                                            "$${p.amount}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RescueRedLight,
                                            fontWeight = FontWeight.Black
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Fecha: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(p.timestamp)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnRescueSurfaceSubtle
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (p.status == "APPROVED") Color(0xFF4CAF50).copy(alpha = 0.2f) else RescueOrange.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = if (p.status == "APPROVED") "APROBADO" else "PENDIENTE",
                                                color = if (p.status == "APPROVED") Color(0xFF4CAF50) else RescueOrange,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 8. Participant Dashboard Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantDashboardScreen(viewModel: AppViewModel) {
    val userSession by viewModel.currentUser.collectAsState()
    
    // Bottom bar selected view
    var activeSubView by remember { mutableStateOf("outbox") } // "outbox", "payments", "grades", "complaints"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("S.O.S Life Rescue", fontWeight = FontWeight.Black)
                        Text(
                            "Participante: ${userSession?.firstName} ${userSession?.lastName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RescueCyan
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar", tint = RescueRedLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RescueSurface)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = RescueSurface,
                contentColor = RescueCyan
            ) {
                NavigationBarItem(
                    selected = activeSubView == "outbox",
                    onClick = { activeSubView = "outbox" },
                    icon = { Icon(Icons.Filled.Mail, contentDescription = null) },
                    label = { Text("Enviar Archivos", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnRescueSurface,
                        selectedTextColor = RescueCyan,
                        indicatorColor = RescueCyan.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeSubView == "payments",
                    onClick = { activeSubView = "payments" },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null) },
                    label = { Text("Pagar Cuota", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnRescueSurface,
                        selectedTextColor = RescueCyan,
                        indicatorColor = RescueCyan.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeSubView == "grades",
                    onClick = { activeSubView = "grades" },
                    icon = { Icon(Icons.Filled.Grading, contentDescription = null) },
                    label = { Text("Mis Notas", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnRescueSurface,
                        selectedTextColor = RescueCyan,
                        indicatorColor = RescueCyan.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = activeSubView == "complaints",
                    onClick = { activeSubView = "complaints" },
                    icon = { Icon(Icons.Filled.Warning, contentDescription = null) },
                    label = { Text("Quejas", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnRescueSurface,
                        selectedTextColor = RescueCyan,
                        indicatorColor = RescueCyan.copy(alpha = 0.2f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (activeSubView) {
                "outbox" -> MailOutboxSubView(viewModel)
                "payments" -> ParticipantPaymentSubView(viewModel)
                "grades" -> ParticipantGradesSubView(viewModel)
                "complaints" -> ParticipantComplaintsSubView(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantComplaintsSubView(viewModel: AppViewModel) {
    val targetName by viewModel.complaintTargetName.collectAsState()
    val compType by viewModel.complaintType.collectAsState()
    val whenHappened by viewModel.complaintWhenHappened.collectAsState()
    val instOnDuty by viewModel.complaintInstructorOnDuty.collectAsState()

    val successMsg by viewModel.complaintSuccessMessage.collectAsState()
    val errorMsg by viewModel.complaintErrorMessage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = RescueOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BUZÓN DE QUEJAS Y REPORTES",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RescueOrange
                        )
                    }

                    Text(
                        text = "Su reporte será enviado de forma segura y confidencial al Administrador de S.O.S Life Rescue. Por favor complete los siguientes campos para que podamos investigar el incidente de manera rigurosa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = targetName,
                        onValueChange = { viewModel.complaintTargetName.value = it },
                        label = { Text("Nombre del Instructor o Participante involucrado") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        placeholder = { Text("Ej: Instructor Juan Pérez o Participante Carlos") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("complaint_target_name_input"),
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueOrange)
                    )

                    OutlinedTextField(
                        value = compType,
                        onValueChange = { viewModel.complaintType.value = it },
                        label = { Text("Tipo de queja") },
                        leadingIcon = { Icon(Icons.Filled.Gavel, contentDescription = null) },
                        placeholder = { Text("Ej: Ausencia, trato inadecuado, mal uso de equipo...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("complaint_type_input"),
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueOrange)
                    )

                    OutlinedTextField(
                        value = whenHappened,
                        onValueChange = { viewModel.complaintWhenHappened.value = it },
                        label = { Text("¿Cuándo sucedió?") },
                        leadingIcon = { Icon(Icons.Filled.Event, contentDescription = null) },
                        placeholder = { Text("Ej: Hoy a las 4:00 PM / Sábado pasado en práctica") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("complaint_date_input"),
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueOrange)
                    )

                    OutlinedTextField(
                        value = instOnDuty,
                        onValueChange = { viewModel.complaintInstructorOnDuty.value = it },
                        label = { Text("Instructor de turno o presente") },
                        leadingIcon = { Icon(Icons.Filled.SupervisorAccount, contentDescription = null) },
                        placeholder = { Text("Ej: Instructor Gómez") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                            .testTag("complaint_instructor_on_duty_input"),
                        singleLine = true,
                        colors = rescueTextFieldColors(RescueOrange)
                    )

                    successMsg?.let {
                        Text(
                            text = it,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    errorMsg?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.submitComplaint() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("complaint_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueOrange)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviar Queja / Reporte", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

// Sub-View: Sending Documents / Custom interactive SMTP simulation
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MailOutboxSubView(viewModel: AppViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val mailDest by viewModel.mailTo.collectAsState()
    val mailSubj by viewModel.mailSubject.collectAsState()
    val mailBodyText by viewModel.mailBody.collectAsState()
    val chosenFileName by viewModel.mailAttachedFileName.collectAsState()
    val chosenFileType by viewModel.mailAttachedFileType.collectAsState()
    val chosenFileSize by viewModel.mailAttachedFileSize.collectAsState()

    val isSending by viewModel.isSendingMail.collectAsState()
    val statusText by viewModel.sendMailStatusText.collectAsState()
    val progressPercent by viewModel.sendMailProgress.collectAsState()
    val successText by viewModel.mailSuccessMessage.collectAsState()

    val sentFilesHistory by viewModel.currentUsersSentFiles.collectAsState()

    var showFilePickerMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "ENVÍO EXCLUSIVO DE ARCHIVOS (SMTP SOS)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = RescueRedLight,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        "Su cuenta '${user?.email}' está autenticada para interactuar encriptadamente con nuestros servidores de emergencias.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnRescueSurfaceSubtle,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = user?.email ?: "",
                        onValueChange = {},
                        label = { Text("De (Remitente Autenticado)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = rescueTextFieldColors(RescueCyan),
                        enabled = false
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = mailDest,
                        onValueChange = { viewModel.mailTo.value = it },
                        label = { Text("Para (Correo Destinatario)") },
                        placeholder = { Text("destinatario@correo.com") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mail_recipient_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = mailSubj,
                        onValueChange = { viewModel.mailSubject.value = it },
                        label = { Text("Asunto") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mail_subject_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = mailBodyText,
                        onValueChange = { viewModel.mailBody.value = it },
                        label = { Text("Mensaje") },
                        placeholder = { Text("Escriba los detalles de los suministros adjuntos...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mail_body_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        minLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated Custom File Chooser
                    Text(
                        "Documento Adjunto Seleccionado:",
                        style = MaterialTheme.typography.bodySmall,
                        color = RescueCyan
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RescueSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (chosenFileType == "PHOTO") Icons.Filled.PhotoLibrary 
                                                 else if (chosenFileType == "VIDEO") Icons.Filled.VideoLibrary 
                                                 else Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = RescueRedLight,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = chosenFileName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = OnRescueSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$chosenFileType • $chosenFileSize",
                                        fontSize = 11.sp,
                                        color = OnRescueSurfaceSubtle
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box {
                            Button(
                                onClick = { showFilePickerMenu = true },
                                colors = ButtonDefaults.buttonColors(containerColor = RescueSurfaceVariant)
                            ) {
                                Icon(Icons.Filled.AttachFile, contentDescription = "Elegir archivo", tint = RescueCyan)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cambiar")
                            }

                            DropdownMenu(
                                expanded = showFilePickerMenu,
                                onDismissRequest = { showFilePickerMenu = false },
                                modifier = Modifier.background(RescueSurfaceVariant)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("📄 manual_primeros_auxilios.pdf (2.4 MB)", color = OnRescueSurface) },
                                    onClick = {
                                        viewModel.mailAttachedFileName.value = "manual_primeros_auxilios.pdf"
                                        viewModel.mailAttachedFileType.value = "DOCUMENT"
                                        viewModel.mailAttachedFileSize.value = "2.4 MB"
                                        showFilePickerMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🖼️ foto_inspeccion_accidente.jpg (1.8 MB)", color = OnRescueSurface) },
                                    onClick = {
                                        viewModel.mailAttachedFileName.value = "foto_inspeccion_accidente.jpg"
                                        viewModel.mailAttachedFileType.value = "PHOTO"
                                        viewModel.mailAttachedFileSize.value = "1.8 MB"
                                        showFilePickerMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🎬 video_simulacro_rescate.mp4 (14.2 MB)", color = OnRescueSurface) },
                                    onClick = {
                                        viewModel.mailAttachedFileName.value = "video_simulacro_rescate.mp4"
                                        viewModel.mailAttachedFileType.value = "VIDEO"
                                        viewModel.mailAttachedFileSize.value = "14.2 MB"
                                        showFilePickerMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (isSending) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(statusText, color = RescueCyan, style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(
                                progress = progressPercent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                color = RescueRed,
                                trackColor = Color.DarkGray
                            )
                        }
                    } else {
                        successText?.let {
                            Text(
                                text = it,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }

                        Button(
                            onClick = { viewModel.sendMailSimulator() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_mail_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = RescueRed),
                            enabled = mailDest.isNotEmpty() && mailSubj.isNotEmpty()
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mandar Documentos", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Historial de Envíos en este Dispositivo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnRescueSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (sentFilesHistory.isEmpty()) {
            item {
                Text(
                    "No ha despachado ningún correo aún.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        } else {
            items(sentFilesHistory) { mail ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Para: ${mail.recipientEmail}", fontWeight = FontWeight.Bold, color = OnRescueSurface)
                                Text("Asunto: ${mail.subject}", style = MaterialTheme.typography.bodyMedium, color = RescueCyan)
                            }
                            Text(
                                SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(mail.timestamp),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            mail.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnRescueBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Attached marker
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(RescueSurface, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Attachment,
                                contentDescription = null,
                                tint = RescueRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${mail.fileName} (${mail.fileSize})",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnRescueSurfaceSubtle
                            )
                        }
                    }
                }
            }
        }
    }
}

// Sub-View: Enviar pago / Registración de transferencia
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantPaymentSubView(viewModel: AppViewModel) {
    val refNo by viewModel.paymentRef.collectAsState()
    val payAmount by viewModel.paymentAmount.collectAsState()
    val payBank by viewModel.paymentBank.collectAsState()
    val textComments by viewModel.paymentComments.collectAsState()

    val successMsg by viewModel.paymentSuccessMessage.collectAsState()
    val errorMsg by viewModel.paymentErrorMessage.collectAsState()

    val paymentsLog by viewModel.currentUsersPayments.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RescueSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "SUBIR REFERENCIA DE PAGO",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = RescueCyan,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = refNo,
                        onValueChange = { viewModel.paymentRef.value = it },
                        label = { Text("Número de Referencia") },
                        placeholder = { Text("Ej: 837429184") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_ref_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = payAmount,
                        onValueChange = { viewModel.paymentAmount.value = it },
                        label = { Text("Monto Transferido ($)") },
                        placeholder = { Text("Ej: 450.0") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_amount_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = payBank,
                        onValueChange = { viewModel.paymentBank.value = it },
                        label = { Text("Banco Emisor") },
                        placeholder = { Text("Ej: Banesco, BBVA, Banco Nacional") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_bank_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = textComments,
                        onValueChange = { viewModel.paymentComments.value = it },
                        label = { Text("Comentarios Adicionales") },
                        placeholder = { Text("Ej: Pago de cuota de inscripción Curso RCP") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_comments_input"),
                        colors = rescueTextFieldColors(RescueCyan),
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    successMsg?.let {
                        Text(
                            it,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    errorMsg?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        onClick = { viewModel.submitPayment() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("payment_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = RescueRed)
                    ) {
                        Text("Registrar Reporte de Transferencia", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        item {
            Text(
                "Mis Pagos Con S.O.S Life Rescue",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnRescueSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (paymentsLog.isEmpty()) {
            item {
                Text(
                    "No ha registrado ningún pago todavía.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        } else {
            items(paymentsLog) { p ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Ref #: ${p.referenceNumber}", fontWeight = FontWeight.Bold, color = OnRescueSurface)
                                Text("Banco: ${p.bankName}", style = MaterialTheme.typography.bodySmall, color = OnRescueSurfaceSubtle)
                            }
                            Text(
                                "$${p.amount}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = RescueRedLight
                            )
                        }

                        if (p.comments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Concepto: ${p.comments}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnRescueSurfaceSubtle
                            )
                        }

                        Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(p.timestamp),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (p.status == "APPROVED") Color(0xFF4CAF50).copy(alpha = 0.2f) else RescueOrange.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (p.status == "APPROVED") "APROBADO POR ADMIN" else "ACCESO PENDIENTE",
                                    color = if (p.status == "APPROVED") Color(0xFF4CAF50) else RescueOrange,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Sub-View: Calificaciones de participante
@Composable
fun ParticipantGradesSubView(viewModel: AppViewModel) {
    val participantGrades by viewModel.currentUsersGrades.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "BOLETÍN NOTAS Y CALIFICACIONES OFICIALES",
                fontWeight = FontWeight.Bold,
                color = RescueCyan,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                "Consulte todas las certificaciones de capacitación aprobadas emitidas por sus instructores.",
                style = MaterialTheme.typography.bodySmall,
                color = OnRescueSurfaceSubtle,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (participantGrades.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = RescueOrange,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Aún no tiene calificaciones registradas por un Instructor.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnRescueSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(participantGrades) { g ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RescueSurface),
                    border = BorderStroke(1.dp, RescueSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = g.subject,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnRescueSurface
                                )
                                Text(
                                    text = "Instructor: ${g.instructorEmail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnRescueSurfaceSubtle
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (g.score >= 70.0) Color(0xFF4CAF50) else RescueRed,
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${g.score.toInt()}",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "of 100",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        if (g.comments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RescueSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Feedback del Instructor:\n${g.comments}",
                                    modifier = Modifier.padding(10.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnRescueBackground
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Fecha de emisión: ${SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault()).format(g.timestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}
