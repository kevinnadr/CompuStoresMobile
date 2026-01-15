package com.example.compustores.view

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.compustores.R
import com.example.compustores.model.Produk
import com.example.compustores.viewmodel.HomeUiState
import com.example.compustores.viewmodel.HomeViewModel
import java.text.NumberFormat
import java.util.Locale

// --- FUNGSI FORMAT RUPIAH ---
fun formatRupiah(number: Double): String {
    val localeID = Locale("in", "ID")
    val numberFormat = NumberFormat.getCurrencyInstance(localeID)
    numberFormat.maximumFractionDigits = 0 // Hilangkan koma nol (Rp10.000)
    return numberFormat.format(number)
}

@Composable
fun HomeScreen(
    homeUiState: HomeUiState,
    retryAction: () -> Unit,
    navigateToItemEntry: () -> Unit,
    onDetailClick: (Int) -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory), // Inject ViewModel
    modifier: Modifier = Modifier
) {
    val userModel by viewModel.userState.collectAsState()

    val isAdmin = userModel.isLoggedIn && userModel.role == "admin"
    // --- LOGIKA AUTO REFRESH (LIFECYCLE) ---
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Saat kembali ke halaman ini, refresh data (sesuai search query terakhir)
                viewModel.getProduk(viewModel.searchQuery)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        floatingActionButton = {
            // HANYA TAMPIL JIKA ADMIN
            if (isAdmin) {
                FloatingActionButton(onClick = navigateToItemEntry) {
                    Text("+")
                }
            }
        }
    ) { innerPadding ->
        // Gunakan Column agar SearchBar di atas, Grid di bawah
        Column(modifier = modifier.padding(innerPadding)) {

            // 1. SEARCH BAR
            ProdukSearchBar(
                query = viewModel.searchQuery,
                onQueryChange = viewModel::onSearchTextChange
            )

            // 2. KONTEN UTAMA
            Box(modifier = Modifier.fillMaxSize()) {
                when (homeUiState) {
                    is HomeUiState.Loading -> LoadingScreen()
                    is HomeUiState.Success -> ResultScreen(
                        produkList = homeUiState.produk,
                        onDetailClick = onDetailClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    is HomeUiState.Error -> ErrorScreen(retryAction)
                }
            }
        }
    }
}

// --- KOMPONEN SEARCH BAR ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Cari barang...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp, top = 8.dp), // Padding rapi
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

// --- TAMPILAN LOADING ---
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    ) {
        CircularProgressIndicator()
    }
}

// --- TAMPILAN ERROR ---
@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.txt_error_load),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp)
        )
        Button(onClick = retryAction) {
            Text(stringResource(R.string.btn_retry))
        }
    }
}

// --- TAMPILAN GRID BARANG ---
@Composable
fun ResultScreen(
    produkList: List<Produk>,
    onDetailClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Cek jika hasil search kosong
    if (produkList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Tidak ada barang ditemukan")
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
        ) {
            items(produkList) { produk ->
                ProdukCard(
                    produk = produk,
                    onClick = { onDetailClick(produk.id) }
                )
            }
        }
    }
}

// --- KARTU PRODUK ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukCard(
    produk: Produk,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Gambar
            AsyncImage(
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(produk.foto ?: "")
                    .crossfade(true)
                    .build(),
                error = painterResource(R.drawable.ic_launcher_background),
                placeholder = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(R.string.content_desc_product),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

            // Teks Info
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = produk.namaBarang ?: stringResource(R.string.txt_tanpa_nama),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    text = formatRupiah(produk.harga),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${stringResource(R.string.txt_stok)} ${produk.stok}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}