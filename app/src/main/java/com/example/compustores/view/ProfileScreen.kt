package com.example.compustores.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.compustores.viewmodel.ProfileViewModel

/* ===================== WARNA TEMA ===================== */
val DarkBg = Color(0xFF0F172A)
val DarkCard = Color(0xFF1E293B)
val AccentGold = Color(0xFFFFC107)
val SoftGray = Color(0xFFF1F5F9)

/* ===================== MAIN SCREEN ===================== */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navigateBack: () -> Unit = {},
    navigateToEdit: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val userState by viewModel.userState.collectAsState(initial = null)
    val isAdmin = userState?.role == "admin"

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (isAdmin) "Admin Profile" else "My Profile",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBg,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftGray)
                .padding(padding)
        ) {
            if (userState?.isLoggedIn == false) {
                LoginForm(viewModel)
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    ProfileHeader(viewModel, isAdmin)
                    Spacer(modifier = Modifier.height(24.dp))
                    ProfileInfo(viewModel)
                    Spacer(modifier = Modifier.height(24.dp))
                    ActionButtons(isAdmin, navigateToEdit, viewModel)
                }
            }
        }
    }
}

/* ===================== HEADER ===================== */
@Composable
fun ProfileHeader(viewModel: ProfileViewModel, isAdmin: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(
                Brush.verticalGradient(listOf(DarkBg, DarkCard))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Box(
                modifier = Modifier
                    .size(140.dp)
                    .border(
                        4.dp,
                        Brush.linearGradient(listOf(AccentGold, Color.White)),
                        CircleShape
                    )
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.fotoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(viewModel.fotoUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        null,
                        tint = Color.Gray,
                        modifier = Modifier.size(70.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                viewModel.nama.ifEmpty { "Pengguna Baru" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                viewModel.email,
                fontSize = 14.sp,
                color = Color.LightGray
            )

            if (isAdmin) {
                Spacer(modifier = Modifier.height(6.dp))
                AssistChip(
                    onClick = {},
                    label = { Text("Administrator") },
                    leadingIcon = {
                        Icon(Icons.Default.Star, null, tint = Color.Black)
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = AccentGold
                    )
                )
            }
        }
    }
}

/* ===================== INFO AKUN ===================== */
@Composable
fun ProfileInfo(viewModel: ProfileViewModel) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Account Information",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            InfoItem(Icons.Default.Person, "Nama Lengkap", viewModel.nama)
            InfoItem(Icons.Default.Call, "Nomor HP", viewModel.noHp)
            InfoItem(Icons.Default.Home, "Alamat", viewModel.alamat)
        }
    }
}

@Composable
fun InfoItem(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = AccentGold)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(value.ifEmpty { "-" }, fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ===================== ACTION BUTTON ===================== */
@Composable
fun ActionButtons(
    isAdmin: Boolean,
    navigateToEdit: () -> Unit,
    viewModel: ProfileViewModel
) {
    Column(modifier = Modifier.padding(16.dp)) {

        if (!isAdmin) {
            Button(
                onClick = navigateToEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBg)
            ) {
                Icon(Icons.Default.Edit, null, tint = AccentGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = { viewModel.logout() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color.Red)
        ) {
            Text("Logout", color = Color.Red)
        }
    }
}

/* ===================== LOGIN ===================== */
@Composable
fun LoginForm(viewModel: ProfileViewModel) {
    Card(
        modifier = Modifier.padding(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Login",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.emailInput,
                onValueChange = { viewModel.emailInput = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = viewModel.passwordInput,
                onValueChange = { viewModel.passwordInput = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.login() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkBg)
            ) {
                Text("Masuk", color = AccentGold)
            }
        }
    }
}
