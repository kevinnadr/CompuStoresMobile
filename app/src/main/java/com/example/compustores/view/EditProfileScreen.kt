package com.example.compustores.view

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.compustores.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navigateBack: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val context = LocalContext.current

    // Set Mode Edit = True saat masuk halaman ini
    LaunchedEffect(Unit) {
        viewModel.isEditing = true
        viewModel.loadUserProfile() // Muat data lama buat diedit
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) viewModel.selectedImageUri = uri }
    )

    var showConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profil") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Batal")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- FOTO PROFIL (BISA DIKLIK) ---
            Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.padding(bottom = 24.dp)) {
                Box(
                    modifier = Modifier
                        .size(130.dp).clip(CircleShape)
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .background(Color.LightGray)
                        .clickable {
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val imageModel = viewModel.selectedImageUri ?: viewModel.fotoUrl.ifEmpty { null }
                    if (imageModel != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(imageModel).crossfade(true).build(),
                            contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Default.Person, null, modifier = Modifier.size(64.dp), tint = Color.White)
                    }
                }
                Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.primary, CircleShape).padding(8.dp))
            }

            // --- FORM INPUT ---
            OutlinedTextField(
                value = viewModel.nama, onValueChange = { viewModel.nama = it },
                label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = viewModel.noHp, onValueChange = { viewModel.noHp = it },
                label = { Text("Nomor HP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = viewModel.alamat, onValueChange = { viewModel.alamat = it },
                label = { Text("Alamat Pengiriman") }, modifier = Modifier.fillMaxWidth(), minLines = 3
            )
            Spacer(modifier = Modifier.height(32.dp))

            // --- TOMBOL SIMPAN ---
            Button(
                onClick = {
                    if (viewModel.nama.isBlank() || viewModel.noHp.isBlank() || viewModel.alamat.isBlank()) {
                        Toast.makeText(context, "Semua data wajib diisi!", Toast.LENGTH_SHORT).show()
                    } else {
                        showConfirmDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan Perubahan")
            }
        }

        // DIALOG KONFIRMASI
        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("Simpan?") },
                text = { Text("Pastikan data diri Anda sudah benar.") },
                confirmButton = {
                    Button(onClick = {
                        showConfirmDialog = false
                        viewModel.saveProfile(context) {
                            Toast.makeText(context, "Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                            navigateBack() // KEMBALI KE HALAMAN PROFIL SETELAH SIMPAN
                        }
                    }) { Text("Ya, Simpan") }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) { Text("Batal") }
                }
            )
        }
    }
}