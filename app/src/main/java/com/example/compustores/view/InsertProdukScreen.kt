package com.example.compustores.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.compustores.R
import com.example.compustores.viewmodel.InsertUiEvent
import com.example.compustores.viewmodel.InsertViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertProdukScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InsertViewModel = viewModel(factory = InsertViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    // Judul Halaman dari strings.xml
                    Text(stringResource(R.string.title_tambah_barang))
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryBody(
            insertUiState = viewModel.uiState.insertUiEvent,
            onValueChange = viewModel::updateInsertState,
            onSaveClick = {
                // MULAI PROSES SIMPAN
                coroutineScope.launch {
                    // 1. Panggil fungsi insert (Tunggu sampai selesai)
                    viewModel.insertProduk()

                    // 2. Baru kembali ke halaman Home
                    navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryBody(
    insertUiState: InsertUiEvent,
    onValueChange: (InsertUiEvent) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()), // Agar bisa discroll jika layar kecil
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. INPUT NAMA
        OutlinedTextField(
            value = insertUiState.nama,
            onValueChange = { onValueChange(insertUiState.copy(nama = it)) },
            label = { Text(stringResource(R.string.label_nama_barang)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // 2. INPUT KATEGORI
        OutlinedTextField(
            value = insertUiState.kategori,
            onValueChange = { onValueChange(insertUiState.copy(kategori = it)) },
            label = { Text(stringResource(R.string.label_kategori)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // 3. INPUT HARGA (Keyboard Angka)
        OutlinedTextField(
            value = insertUiState.harga,
            onValueChange = { onValueChange(insertUiState.copy(harga = it)) },
            label = { Text(stringResource(R.string.label_harga)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // 4. INPUT STOK (Keyboard Angka)
        OutlinedTextField(
            value = insertUiState.stok,
            onValueChange = { onValueChange(insertUiState.copy(stok = it)) },
            label = { Text(stringResource(R.string.label_stok)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // 5. INPUT DESKRIPSI (Bisa multi-line)
        OutlinedTextField(
            value = insertUiState.deskripsi,
            onValueChange = { onValueChange(insertUiState.copy(deskripsi = it)) },
            label = { Text(stringResource(R.string.label_deskripsi)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3 // Kotak lebih tinggi
        )

        // 6. INPUT LINK FOTO
        OutlinedTextField(
            value = insertUiState.foto,
            onValueChange = { onValueChange(insertUiState.copy(foto = it)) },
            label = { Text(stringResource(R.string.label_foto_url)) },
            placeholder = { Text(stringResource(R.string.placeholder_url)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // TOMBOL SIMPAN
        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = insertUiState.nama.isNotEmpty() // Tombol mati jika nama kosong (validasi simpel)
        ) {
            Text(stringResource(R.string.btn_simpan))
        }
    }
}