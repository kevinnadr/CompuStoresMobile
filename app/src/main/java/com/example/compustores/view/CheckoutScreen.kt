package com.example.compustores.view

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.compustores.R
import com.example.compustores.utils.QrCodeHelper
import com.example.compustores.viewmodel.CheckoutViewModel
import java.text.NumberFormat
import java.util.Locale

fun formatRupiahCheckout(number: Double): String {
    val localeID = Locale("in", "ID")
    val numberFormat = NumberFormat.getCurrencyInstance(localeID)
    numberFormat.maximumFractionDigits = 0
    return numberFormat.format(number)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navigateBack: () -> Unit,
    navigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CheckoutViewModel = viewModel(factory = CheckoutViewModel.Factory)
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.loadData()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val produk = viewModel.produk
    val user = viewModel.userDetail
    val context = LocalContext.current
    var showQrisDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (produk != null) {
                BottomAppBar(containerColor = Color.White, tonalElevation = 8.dp, modifier = Modifier.height(90.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Pembayaran", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = formatRupiahCheckout(viewModel.totalBayar),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                if (user?.alamat.isNullOrEmpty()) {
                                    Toast.makeText(context, "Isi alamat di Profile dulu!", Toast.LENGTH_SHORT).show()
                                    navigateToProfile()
                                } else {
                                    if (viewModel.metodePembayaran == "QRIS") {
                                        showQrisDialog = true
                                    } else {
                                        // PANGGIL FUNGSI SUBMIT DENGAN CONTEXT
                                        viewModel.submitOrder(context) {
                                            Toast.makeText(context, "Pesanan Berhasil Dibuat!", Toast.LENGTH_LONG).show()
                                            navigateBack()
                                        }
                                    }
                                }
                            },
                            enabled = !viewModel.isLoading,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (viewModel.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                            } else {
                                Text("Beli (${viewModel.jumlahBeli})")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (produk != null && user != null) {
            Column(
                modifier = modifier.padding(innerPadding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ALAMAT
                Card(colors = CardDefaults.cardColors(Color(0xFFFFF3E0)), modifier = Modifier.fillMaxWidth().clickable { navigateToProfile() }) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, null, tint = Color(0xFFE65100))
                            Spacer(Modifier.width(8.dp))
                            Text("Alamat Pengiriman", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        if (user.alamat.isNullOrEmpty()) Text("Klik untuk isi alamat", color = MaterialTheme.colorScheme.error)
                        else { Text("${user.nama ?: ""} | ${user.noHp ?: ""}", fontWeight = FontWeight.SemiBold); Text(user.alamat ?: "") }
                    }
                }

                // PRODUK
                Text("Rincian Produk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row {
                            AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(produk.foto ?: "").crossfade(true).build(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray))
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(produk.namaBarang ?: "Produk", style = MaterialTheme.typography.titleMedium, maxLines = 2)
                                Text("Stok: ${produk.stok}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Spacer(Modifier.height(4.dp))
                                Text(formatRupiahCheckout(produk.harga), fontWeight = FontWeight.Bold)
                            }
                        }
                        Divider(Modifier.padding(vertical = 12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Jumlah Beli")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilledIconButton(onClick = { viewModel.kurangJumlah() }, enabled = viewModel.jumlahBeli > 1, modifier = Modifier.size(36.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.LightGray)) { Text("-", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                                Text(viewModel.jumlahBeli.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                                FilledIconButton(onClick = { viewModel.tambahJumlah() }, enabled = viewModel.jumlahBeli < 10 && viewModel.jumlahBeli < produk.stok, modifier = Modifier.size(36.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)) { Icon(Icons.Default.Add, null, tint = Color.White) }
                            }
                        }
                        if (viewModel.jumlahBeli >= 10) Text("Maks 10 item", color = Color.Red, fontSize = 12.sp)
                        else if (viewModel.jumlahBeli >= produk.stok) Text("Stok Maksimum", color = Color.Red, fontSize = 12.sp)
                    }
                }

                // PEMBAYARAN
                Text("Metode Pembayaran", fontWeight = FontWeight.Bold)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(Modifier.clickable { viewModel.metodePembayaran = "QRIS" }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = viewModel.metodePembayaran == "QRIS", onClick = { viewModel.metodePembayaran = "QRIS" })
                            Column { Text("QRIS", fontWeight = FontWeight.Bold); Text("Scan Barcode", fontSize = 12.sp, color = Color.Gray) }
                        }
                        Divider()
                        Column(Modifier.clickable { viewModel.metodePembayaran = "Transfer" }.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = viewModel.metodePembayaran == "Transfer", onClick = { viewModel.metodePembayaran = "Transfer" })
                                Text("Transfer Bank", fontWeight = FontWeight.Bold)
                            }
                            if (viewModel.metodePembayaran == "Transfer") {
                                Card(colors = CardDefaults.cardColors(Color(0xFFE3F2FD)), modifier = Modifier.padding(start=12.dp, top=8.dp).fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Bank BCA", fontWeight = FontWeight.Bold)
                                        Text("1234-5678-90", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                        Text("A/N PT CompuStore")
                                    }
                                }
                            }
                        }
                        Divider()
                        Row(Modifier.clickable { viewModel.metodePembayaran = "COD" }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = viewModel.metodePembayaran == "COD", onClick = { viewModel.metodePembayaran = "COD" })
                            Column { Text("COD", fontWeight = FontWeight.Bold); Text("Bayar Tunai", fontSize = 12.sp, color = Color.Gray) }
                        }
                    }
                }
                Spacer(Modifier.height(100.dp))
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        }

        if (showQrisDialog && produk != null) {
            val qrContent = "CompuStore\nTotal: ${formatRupiahCheckout(viewModel.totalBayar)}\nRef: ${System.currentTimeMillis()}"
            AlertDialog(
                onDismissRequest = { showQrisDialog = false },
                title = { Text("Scan QRIS", textAlign = TextAlign.Center) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Image(bitmap = QrCodeHelper.generateQrBitmap(qrContent), contentDescription = null, modifier = Modifier.size(200.dp))
                        Spacer(Modifier.height(16.dp))
                        Text(formatRupiahCheckout(viewModel.totalBayar), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        showQrisDialog = false
                        viewModel.submitOrder(context) {
                            Toast.makeText(context, "Pembayaran Berhasil!", Toast.LENGTH_LONG).show()
                            navigateBack()
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Saya Sudah Bayar") }
                },
                dismissButton = { TextButton(onClick = { showQrisDialog = false }) { Text("Batal") } }
            )
        }
    }
}