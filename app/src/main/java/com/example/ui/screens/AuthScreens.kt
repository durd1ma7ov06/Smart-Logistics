package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.AdminCredentials
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeliveryViewModel

// ============================================================
// LOGIN SCREEN - Animated & Blur Effects
// ============================================================

@Composable
fun LoginScreen(
    viewModel: DeliveryViewModel,
    onLoginSuccess: (String) -> Unit, // role
    onGoToRegister: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // Animated gradient background
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Reverse),
        label = "gradientAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F0C29),
                        Color(0xFF302B63),
                        Color(0xFF24243E)
                    ),
                    startY = animOffset * 200f
                )
            )
    ) {
        // Blur decorative circles
        Box(
            modifier = Modifier
                .offset(x = (-50).dp, y = 100.dp)
                .size(200.dp)
                .clip(CircleShape)
                .background(PrimaryYellow.copy(alpha = 0.15f))
                .blur(60.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-30).dp)
                .size(160.dp)
                .clip(CircleShape)
                .background(AccentBlue.copy(alpha = 0.2f))
                .blur(50.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PrimaryYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.LocalPostOffice,
                    "Logo",
                    tint = Color(0xFF0F0C29),
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Smart Pochta",
                color = TextWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Tizimga kirish",
                color = TextGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Phone field
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; errorMessage = "" },
                label = { Text("Telefon raqam") },
                placeholder = { Text("+998XXXXXXXXX") },
                leadingIcon = { Icon(Icons.Default.Phone, "Phone", tint = PrimaryYellow) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryYellow,
                    unfocusedBorderColor = BorderGray,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedLabelColor = PrimaryYellow,
                    unfocusedLabelColor = TextGray
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = "" },
                label = { Text("Parol") },
                leadingIcon = { Icon(Icons.Default.Lock, "Lock", tint = PrimaryYellow) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            "Toggle",
                            tint = TextGray
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryYellow,
                    unfocusedBorderColor = BorderGray,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedLabelColor = PrimaryYellow,
                    unfocusedLabelColor = TextGray
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            // Error message
            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage, color = AccentRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Login button
            Button(
                onClick = {
                    isLoading = true
                    val role = viewModel.authenticateUser(phone.trim(), password.trim())
                    isLoading = false
                    if (role != null) {
                        onLoginSuccess(role)
                    } else {
                        errorMessage = "Telefon yoki parol noto'g'ri!"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow),
                shape = RoundedCornerShape(16.dp),
                enabled = phone.isNotBlank() && password.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = DarkSlateBg,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Kirish", color = DarkSlateBg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Register link
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hisobingiz yo'qmi? ", color = TextGray, fontSize = 14.sp)
                Text(
                    "Ro'yxatdan o'ting",
                    color = PrimaryYellow,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onGoToRegister() }
                )
            }
        }
    }
}

// ============================================================
// REGISTER SCREEN
// ============================================================

@Composable
fun RegisterScreen(
    viewModel: DeliveryViewModel,
    onRegisterSuccess: (String) -> Unit,
    onGoToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "bg2")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000), RepeatMode.Reverse),
        label = "regAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F0C29), Color(0xFF302B63), Color(0xFF24243E)),
                    startY = animOffset * 300f
                )
            )
    ) {
        // Decorative blur
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-40).dp, y = 60.dp)
                .size(180.dp)
                .clip(CircleShape)
                .background(AccentGreen.copy(alpha = 0.12f))
                .blur(50.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text("Ro'yxatdan o'tish", color = TextWhite, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Yangi hisob yarating", color = TextGray, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(32.dp))

            // Full name
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; errorMessage = "" },
                label = { Text("To'liq ism") },
                leadingIcon = { Icon(Icons.Default.Person, "Name", tint = PrimaryYellow) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryYellow, unfocusedBorderColor = BorderGray,
                    focusedTextColor = TextWhite, unfocusedTextColor = TextWhite,
                    focusedLabelColor = PrimaryYellow, unfocusedLabelColor = TextGray
                ),
                shape = RoundedCornerShape(16.dp), singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Phone
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; errorMessage = "" },
                label = { Text("Telefon raqam") },
                placeholder = { Text("+998XXXXXXXXX") },
                leadingIcon = { Icon(Icons.Default.Phone, "Phone", tint = PrimaryYellow) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryYellow, unfocusedBorderColor = BorderGray,
                    focusedTextColor = TextWhite, unfocusedTextColor = TextWhite,
                    focusedLabelColor = PrimaryYellow, unfocusedLabelColor = TextGray
                ),
                shape = RoundedCornerShape(16.dp), singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = "" },
                label = { Text("Parol") },
                leadingIcon = { Icon(Icons.Default.Lock, "Lock", tint = PrimaryYellow) },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryYellow, unfocusedBorderColor = BorderGray,
                    focusedTextColor = TextWhite, unfocusedTextColor = TextWhite,
                    focusedLabelColor = PrimaryYellow, unfocusedLabelColor = TextGray
                ),
                shape = RoundedCornerShape(16.dp), singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Confirm password
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; errorMessage = "" },
                label = { Text("Parolni tasdiqlang") },
                leadingIcon = { Icon(Icons.Default.Lock, "Lock2", tint = PrimaryYellow) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryYellow, unfocusedBorderColor = BorderGray,
                    focusedTextColor = TextWhite, unfocusedTextColor = TextWhite,
                    focusedLabelColor = PrimaryYellow, unfocusedLabelColor = TextGray
                ),
                shape = RoundedCornerShape(16.dp), singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Role selection
            Text("Rolni tanlang:", color = TextGray, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "user" to "Foydalanuvchi",
                    "courier" to "Kuryer",
                    "driver" to "Haydovchi",
                    "dronist" to "Dronist",
                    "moto" to "Mototsiklchi"
                ).forEach { (role, label) ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { selectedRole = role },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryYellow,
                            selectedLabelColor = DarkSlateBg
                        )
                    )
                }
            }

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(errorMessage, color = AccentRed, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Register button
            Button(
                onClick = {
                    when {
                        fullName.isBlank() || phone.isBlank() || password.isBlank() ->
                            errorMessage = "Barcha maydonlarni to'ldiring!"
                        password != confirmPassword ->
                            errorMessage = "Parollar mos kelmaydi!"
                        password.length < 4 ->
                            errorMessage = "Parol kamida 4 ta belgidan iborat bo'lishi kerak!"
                        else -> {
                            val success = viewModel.registerUser(fullName.trim(), phone.trim(), password.trim(), selectedRole)
                            if (success) {
                                onRegisterSuccess(selectedRole)
                            } else {
                                errorMessage = "Bu raqam allaqachon ro'yxatdan o'tgan!"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Ro'yxatdan o'tish", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hisobingiz bormi? ", color = TextGray, fontSize = 14.sp)
                Text(
                    "Kirish",
                    color = PrimaryYellow,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onGoToLogin() }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
