package com.example.compustores.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.compustores.model.Order
import com.example.compustores.viewmodel.RiwayatUiState
import com.example.compustores.viewmodel.RiwayatViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// --- HELPER FORMAT (TETAP SAMA) ---
fun formatTanggal(tanggalRaw: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = inputFormat.parse(tanggalRaw)
        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        outputFormat.timeZone = TimeZone.getDefault()
        outputFormat.format(date ?: return tanggalRaw)
    } catch (e: Exception) { tanggalRaw }
}

fun formatRupiahRiwayat(number: Double): String {
    val localeID = Locale("in", "ID")
    val numberFormat = NumberFormat.getCurrencyInstance(localeID)
    numberFormat.maximumFractionDigits = 0
    return numberFormat.format(number)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen(
    viewModel: RiwayatViewModel = viewModel(factory = RiwayatViewModel.Factory)
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.checkRoleAndLoad()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // STATE UNTUK DIALOG ADMIN
    var showStatusDialog by remember { mutableStateOf(false) }
    var selectedOrder by remember { mutableStateOf<Order?>(null) }

    Scaffold(
        // --- FITUR BARU: TOP BAR DENGAN TOMBOL REFRESH ---
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pesanan") },
                actions = {
                    // Tombol Refresh Manual
                    IconButton(onClick = {
                        viewModel.checkRoleAndLoad() // Panggil ulang data dari server
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Data")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize().background(Color(0xFFF5F5F5))) {
            when (val state = viewModel.uiState) {
                is RiwayatUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is RiwayatUiState.Error -> {
                    Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Gagal memuat data")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.checkRoleAndLoad() }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                is RiwayatUiState.Success -> {
                    if (state.orders.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada riwayat pesanan", color = Color.Gray)
                        }
                    } else {
                        RiwayatList(
                            orders = state.orders,
                            isAdmin = viewModel.isAdmin,
                            onOrderClick = { order ->
                                if (viewModel.isAdmin) {
                                    selectedOrder = order
                                    showStatusDialog = true
                                }
                            }
                        )
                    }
                }
            }
        }

        // --- DIALOG UPDATE STATUS (ADMIN) ---
        if (showStatusDialog && selectedOrder != null) {
            AlertDialog(
                onDismissRequest = { showStatusDialog = false },
                title = { Text("Update Status Pesanan") },
                text = {
                    Column {
                        Text("Pesanan: ${selectedOrder?.namaBarang}")
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Pilih Status Baru:", fontWeight = FontWeight.Bold)

                        val statusList = listOf("Diproses", "Diantar", "Selesai", "Dibatalkan")
                        statusList.forEach { status ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.updateStatus(selectedOrder!!.id, status)
                                        showStatusDialog = false
                                    }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = (selectedOrder?.status == status), onClick = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(status)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showStatusDialog = false }) { Text("Batal") } }
            )
        }
    }
}

@Composable
fun RiwayatList(orders: List<Order>, isAdmin: Boolean, onOrderClick: (Order) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders) { order ->
            OrderCard(order, isAdmin, onOrderClick)
        }
    }
}

@Composable
fun OrderCard(order: Order, isAdmin: Boolean, onClick: (Order) -> Unit) {
    // Logic Warna Status
    val statusString = order.status ?: "Diproses"
    val statusColor = when(statusString) {
        "Selesai" -> Color(0xFF4CAF50) // Hijau
        "Diantar" -> Color(0xFFFF9800) // Oranye
        "Dibatalkan" -> Color(0xFFF44336) // Merah
        else -> Color(0xFF2196F3) // Biru
    }

    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), // Background Putih biar bersih
        modifier = Modifier.clickable(enabled = isAdmin) { onClick(order) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.namaBarang ?: "Barang",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                // Badge Status
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small,
                    border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(text = statusString, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = statusColor)
                        if (isAdmin) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(12.dp), tint = statusColor)
                        }
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))

            // INFO DETAIL
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Jml: ${order.jumlah} | ${formatTanggal(order.tanggal ?: "")}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                    Spacer(modifier = Modifier.height(6.dp))

                    // Metode Pembayaran
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Bayar: ", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text(text = order.metodePembayaran ?: "QRIS", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Alamat Pengiriman
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = order.alamat ?: "Alamat tidak tersedia",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray,
                            maxLines = 2
                        )
                    }

                    // Email User (Khusus Admin)
                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("User: ${order.email ?: "-"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }

                // Harga Total
                Text(
                    text = formatRupiahRiwayat(order.totalHarga),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}