package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AcademyViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: AcademyViewModel) {
    var authMode by remember { mutableStateOf("LOGIN") } // "LOGIN", "SIGNUP", "SURNAME_RECOVERY"

    var name by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("STUDENT") }
    var selectedTier by remember { mutableStateOf("Super 30 Batch") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        viewModel.toastEvent.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DeepNavy
    ) { padValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padValues)
                .background(DeepNavy),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(StellarBlue.copy(alpha = 0.15f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Celestial Academy App Logo",
                        tint = StellarBlue,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "CELESTIAL INSTITUTE OF EDUCATION AND RESEARCH",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CleanWhite,
                    letterSpacing = 1.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Text(
                    text = "Academic Intelligence, Syllabus Matrix & CBT Testing Engine",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Mode Tabs (Sign In / Sign Up / Surname Recovery)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SpaceDark, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (authMode == "LOGIN") StellarBlue else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { authMode = "LOGIN" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "SIGN IN",
                            color = if (authMode == "LOGIN") DeepNavy else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (authMode == "SIGNUP") StellarBlue else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { authMode = "SIGNUP" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "REGISTER",
                            color = if (authMode == "SIGNUP") DeepNavy else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (authMode == "SURNAME_RECOVERY") StellarBlue else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { authMode = "SURNAME_RECOVERY" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "SURNAME KEY",
                            color = if (authMode == "SURNAME_RECOVERY") DeepNavy else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SpaceDark)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (authMode == "SIGNUP") {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name", color = Color.LightGray) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = StellarBlue) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = emailOrPhone,
                            onValueChange = { emailOrPhone = it },
                            label = { Text("Registered Email Address / Phone", color = Color.LightGray) },
                            leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = StellarBlue) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (authMode == "SIGNUP") {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Mobile Contact Number", color = Color.LightGray) },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = StellarBlue) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = surname,
                                onValueChange = { surname = it },
                                label = { Text("Pre-decided Surname (Recovery Key)", color = Color.LightGray) },
                                leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color(0xFFF59E0B)) },
                                placeholder = { Text("e.g. Malhotra, Sharma, Vardhan") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (authMode == "LOGIN") {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password", color = Color.LightGray) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (authMode == "SURNAME_RECOVERY") {
                            OutlinedTextField(
                                value = surname,
                                onValueChange = { surname = it },
                                label = { Text("Enter Pre-decided Surname", color = Color.LightGray) },
                                leadingIcon = { Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF10B981)) },
                                placeholder = { Text("e.g. Vardhan or Malhotra") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Forgot password? Verifying your pre-decided surname unlocks your portal instantly.",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }

                        // Role Selection
                        Column {
                            Text("Portal Authorization Role", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = 1.dp,
                                            color = if (selectedRole == "STUDENT") StellarBlue else Color.Gray,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .background(if (selectedRole == "STUDENT") StellarBlue.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { selectedRole = "STUDENT" }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("STUDENT", color = if (selectedRole == "STUDENT") StellarBlue else Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = 1.dp,
                                            color = if (selectedRole == "ADMIN") StellarBlue else Color.Gray,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .background(if (selectedRole == "ADMIN") StellarBlue.copy(alpha = 0.1f) else Color.Transparent)
                                        .clickable { selectedRole = "ADMIN" }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("ADMIN", color = if (selectedRole == "ADMIN") StellarBlue else Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (authMode == "SIGNUP" && selectedRole == "STUDENT") {
                            Column {
                                Text("Select Dedicated Batch Tier", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                val batches = listOf("Super 30 Batch", "Elite Batch (Mains+Adv)", "Achiever Batch")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    batches.forEach { b ->
                                        val isSel = selectedTier == b
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSel) StellarBlue else Color.DarkGray,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .background(if (isSel) StellarBlue.copy(alpha = 0.1f) else Color.Transparent)
                                                .clickable { selectedTier = b }
                                                .padding(6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(b.split(" ")[0], color = if (isSel) StellarBlue else Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                when (authMode) {
                                    "SIGNUP" -> viewModel.signUp(name, emailOrPhone, phone, selectedRole, selectedTier, surname)
                                    "SURNAME_RECOVERY" -> viewModel.loginWithSurname(emailOrPhone, surname, selectedRole)
                                    else -> viewModel.login(emailOrPhone, selectedRole)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    when (authMode) {
                                        "SIGNUP" -> "AUTHENTICATE REGISTRATION"
                                        "SURNAME_RECOVERY" -> "VERIFY SURNAME & LOG IN"
                                        else -> "SECURE COGNITIVE LOGIN"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
