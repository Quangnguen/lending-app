package com.example.base_app.presentation.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.base_app.presentation.ui.theme.AccentBlue
import com.example.base_app.presentation.ui.theme.DarkBackground
import com.example.base_app.presentation.ui.theme.DarkBorder
import com.example.base_app.presentation.ui.theme.DarkSurface
import com.example.base_app.presentation.ui.theme.TextGray
import com.example.base_app.presentation.viewmodel.AuthViewModel  // Thêm import này
import kotlinx.coroutines.launch

// Màu sắc cho dark theme
private val DarkSurface = Color(0xFF161B22)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Tab state: 0 = Login, 1 = Register
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Login fields
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginEmailInteracted by remember { mutableStateOf(false) }
    var loginPasswordInteracted by remember { mutableStateOf(false) }
    
    // Register fields
    var registerFullName by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var registerConfirmPassword by remember { mutableStateOf("") }
    var registerFullNameInteracted by remember { mutableStateOf(false) }
    var registerEmailInteracted by remember { mutableStateOf(false) }
    var registerPasswordInteracted by remember { mutableStateOf(false) }
    var registerConfirmPasswordInteracted by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Login validation
    val loginEmailError by remember(loginEmail, loginEmailInteracted) {
        derivedStateOf {
            if (loginEmailInteracted && loginEmail.isBlank()) "Email không được để trống"
            else if (loginEmailInteracted && !loginEmail.contains("@")) "Email không hợp lệ"
            else null
        }
    }
    
    val loginPasswordError by remember(loginPassword, loginPasswordInteracted) {
        derivedStateOf {
            if (loginPasswordInteracted && loginPassword.isBlank()) "Mật khẩu không được để trống"
            else if (loginPasswordInteracted && loginPassword.length < 6) "Mật khẩu phải có ít nhất 6 ký tự"
            else null
        }
    }

    // Register validation
    val registerFullNameError by remember(registerFullName, registerFullNameInteracted) {
        derivedStateOf {
            if (registerFullNameInteracted && registerFullName.isBlank()) "Họ tên không được để trống"
            else if (registerFullNameInteracted && registerFullName.length > 50) "Họ tên không được quá 50 ký tự"
            else null
        }
    }
    
    val registerEmailError by remember(registerEmail, registerEmailInteracted) {
        derivedStateOf {
            if (registerEmailInteracted && registerEmail.isBlank()) "Email không được để trống"
            else if (registerEmailInteracted && !registerEmail.contains("@")) "Email không hợp lệ"
            else null
        }
    }
    
    val registerPasswordError by remember(registerPassword, registerPasswordInteracted) {
        derivedStateOf {
            if (registerPasswordInteracted && registerPassword.isBlank()) "Mật khẩu không được để trống"
            else if (registerPasswordInteracted && registerPassword.length < 6) "Mật khẩu phải có ít nhất 6 ký tự"
            else if (registerPasswordInteracted && registerPassword.length > 50) "Mật khẩu không được quá 50 ký tự"
            else null
        }
    }
    
    val registerConfirmPasswordError by remember(registerConfirmPassword, registerConfirmPasswordInteracted, registerPassword) {
        derivedStateOf {
            if (registerConfirmPasswordInteracted && registerConfirmPassword.isBlank()) "Vui lòng xác nhận mật khẩu"
            else if (registerConfirmPasswordInteracted && registerConfirmPassword != registerPassword) "Mật khẩu không khớp"
            else null
        }
    }

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            navController.navigate("home") {
                popUpTo("auth") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .systemBarsPadding() // Thêm padding cho system bars (status bar + navigation bar)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState) // Thêm scroll để form không bị che khi có nhiều field
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Shield icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(AccentBlue.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Welcome text
            Text(
                text = "Chào mừng bạn",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Đăng nhập hoặc tạo tài khoản để bắt đầu.",
                color = TextGray,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Tab selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(25.dp))
                    .background(DarkSurface)
                    .padding(4.dp)
            ) {
                // Login tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (selectedTab == 0) DarkBorder else Color.Transparent)
                        .clickable { 
                            selectedTab = 0 
                            viewModel.clearError()
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Đăng nhập",
                        color = if (selectedTab == 0) Color.White else TextGray,
                        fontWeight = if (selectedTab == 0) FontWeight.Medium else FontWeight.Normal
                    )
                }
                
                // Register tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (selectedTab == 1) DarkBorder else Color.Transparent)
                        .clickable { 
                            selectedTab = 1 
                            viewModel.clearError()
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Đăng ký",
                        color = if (selectedTab == 1) Color.White else TextGray,
                        fontWeight = if (selectedTab == 1) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Form content based on selected tab
            if (selectedTab == 0) {
                // LOGIN FORM
                LoginForm(
                    email = loginEmail,
                    onEmailChange = { 
                        loginEmail = it
                        loginEmailInteracted = true
                        viewModel.clearError()
                    },
                    emailError = loginEmailError,
                    password = loginPassword,
                    onPasswordChange = {
                        loginPassword = it
                        loginPasswordInteracted = true
                        viewModel.clearError()
                    },
                    passwordError = loginPasswordError,
                    onForgotPassword = { /* TODO */ },
                    onLogin = {
                        loginEmailInteracted = true
                        loginPasswordInteracted = true
                        if (loginEmailError == null && loginPasswordError == null) {
                            scope.launch {
                                viewModel.login(loginEmail, loginPassword)
                            }
                        }
                    },
                    isLoading = uiState.isLoading,
                    error = uiState.error,
                    isFormValid = loginEmail.isNotBlank() && loginPassword.isNotBlank()
                )
            } else {
                // REGISTER FORM
                RegisterForm(
                    fullName = registerFullName,
                    onFullNameChange = {
                        registerFullName = it
                        registerFullNameInteracted = true
                        viewModel.clearError()
                    },
                    fullNameError = registerFullNameError,
                    email = registerEmail,
                    onEmailChange = {
                        registerEmail = it
                        registerEmailInteracted = true
                        viewModel.clearError()
                    },
                    emailError = registerEmailError,
                    password = registerPassword,
                    onPasswordChange = {
                        registerPassword = it
                        registerPasswordInteracted = true
                        viewModel.clearError()
                    },
                    passwordError = registerPasswordError,
                    confirmPassword = registerConfirmPassword,
                    onConfirmPasswordChange = {
                        registerConfirmPassword = it
                        registerConfirmPasswordInteracted = true
                        viewModel.clearError()
                    },
                    confirmPasswordError = registerConfirmPasswordError,
                    onRegister = {
                        registerFullNameInteracted = true
                        registerEmailInteracted = true
                        registerPasswordInteracted = true
                        registerConfirmPasswordInteracted = true
                        if (registerFullNameError == null && registerEmailError == null &&
                            registerPasswordError == null && registerConfirmPasswordError == null) {
                            scope.launch {
                                viewModel.register(registerEmail, registerFullName, registerPassword)
                            }
                        }
                    },
                    isLoading = uiState.isLoading,
                    error = uiState.error,
                    isFormValid = registerFullName.isNotBlank() && registerEmail.isNotBlank() &&
                            registerPassword.isNotBlank() && registerConfirmPassword.isNotBlank()
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Social login section
            Text(
                text = "Hoặc tiếp tục với",
                color = TextGray,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Apple button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .clickable { /* TODO: Apple login */ },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "",
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Google button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        .clickable { /* TODO: Google login */ },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        color = AccentBlue,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String?,
    onForgotPassword: () -> Unit,
    onLogin: () -> Unit,
    isLoading: Boolean,
    error: String?,
    isFormValid: Boolean
) {
    Column {
        // Email field
        DarkTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email",
            placeholder = "Nhập email của bạn",
            leadingIcon = Icons.Default.Email,
            error = emailError,
            keyboardType = KeyboardType.Email
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password field
        DarkTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Mật khẩu",
            placeholder = "Nhập mật khẩu",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            error = passwordError
        )
        
        // Forgot password
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onForgotPassword) {
                Text(
                    text = "Quên mật khẩu?",
                    color = AccentBlue,
                    fontSize = 14.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Error message
        error?.let {
            Text(
                text = it,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        
        // Login button
        Button(
            onClick = onLogin,
            enabled = isFormValid && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentBlue,
                disabledContainerColor = AccentBlue.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Đăng nhập",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun RegisterForm(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    fullNameError: String?,
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String?,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    confirmPasswordError: String?,
    onRegister: () -> Unit,
    isLoading: Boolean,
    error: String?,
    isFormValid: Boolean
) {
    Column {
        // Full name field
        DarkTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = "Họ và tên",
            placeholder = "Nhập họ và tên",
            leadingIcon = Icons.Default.Person,
            error = fullNameError
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Email field
        DarkTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email",
            placeholder = "Nhập email của bạn",
            leadingIcon = Icons.Default.Email,
            error = emailError,
            keyboardType = KeyboardType.Email
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password field
        DarkTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Mật khẩu",
            placeholder = "Nhập mật khẩu (tối thiểu 6 ký tự)",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            error = passwordError
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Confirm password field
        DarkTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Xác nhận mật khẩu",
            placeholder = "Nhập lại mật khẩu",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            error = confirmPasswordError
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Error message
        error?.let {
            Text(
                text = it,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        
        // Register button
        Button(
            onClick = onRegister,
            enabled = isFormValid && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentBlue,
                disabledContainerColor = AccentBlue.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Đăng ký",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    error: String? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    var passwordVisible by remember { mutableStateOf(false) }
    
    Column {
        Text(
            text = label,
            color = TextGray,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = TextGray.copy(alpha = 0.6f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = TextGray
                )
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) 
                                Icons.Default.Lock 
                            else 
                                Icons.Default.Lock,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = TextGray
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) 
                androidx.compose.ui.text.input.PasswordVisualTransformation() 
            else 
                androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = keyboardType
            ),
            singleLine = true,
            isError = error != null,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = DarkBorder,
                errorBorderColor = Color.Red,
                cursorColor = AccentBlue
            ),
            shape = RoundedCornerShape(12.dp)
        )
        
        if (error != null) {
            Text(
                text = error,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}