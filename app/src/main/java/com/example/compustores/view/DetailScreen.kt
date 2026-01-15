package com.example.compustores.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.compustores.model.Produk
import com.example.compustores.viewmodel.DetailUiState
import com.example.compustores.viewmodel.DetailViewModel
import java.text.NumberFormat
import java.util.Locale

// Fungsi Format Rupiah
fun formatRupiahDetail(number: Double): String {
    val localeID = Locale("in", "ID")
    val numberFormat = NumberFormat.getCurrencyInstance(localeID)
    numberFormat.maximumFractionDigits = 0
    return numberFormat.format(number)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navigateBack: () -> Unit,
    navigateToCheckout: (Int) -> Unit, // Menerima ID Produk untuk lanjut checkout
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.Factory)
) {
    // Load data saat pertama kali dibuka
    LaunchedEffect(Unit) {
        viewModel.getProdukDetail()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Produk") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            // Tampilkan tombol Beli hanya jika data sukses dimuat
            if (viewModel.uiState is DetailUiState.Success) {
                val produk = (viewModel.uiState as DetailUiState.Success).produk
                BottomAppBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Harga:", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = formatRupiahDetail(produk.harga),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Button(
                            onClick = { navigateToCheckout(produk.id) },
                            shape = RoundedCornerShape(8.dp),
                            enabled = produk.stok > 0
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (produk.stok > 0) "Beli Sekarang" else "Stok Habis")
                        }
                    }
                }
            }
        }
    ) { innerPadding -> // <-- Parameter innerPadding ini yang tadi bikin error jika tidak ditulis

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFF9F9F9))
        ) {
            when (val state = viewModel.uiState) {
                is DetailUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is DetailUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Gagal memuat data")
                        Button(onClick = { viewModel.getProdukDetail() }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                is DetailUiState.Success -> {
                    val produk = state.produk
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Gambar Produk
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(produk.foto)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .background(Color.White)
                        )

                        // Info Produk
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = produk.namaBarang ?: "Nama Tidak Diketahui",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = produk.kategori ?: "Kategori Tidak Diketahui",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Stok: ${produk.stok}", color = Color.Gray)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Deskripsi", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = produk.deskripsi ?: "Tidak ada deskripsi",
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 24.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}