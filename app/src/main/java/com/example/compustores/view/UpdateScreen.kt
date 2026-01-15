package com.example.compustores.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.compustores.viewmodel.UpdateViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UpdateViewModel = viewModel(factory = UpdateViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Produk") }, // Judul Beda
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->

        // PANGGIL FORMULIR YANG SAMA DENGAN INSERT
        // Pastikan EntryBody bisa diakses (public di file InsertProdukScreen.kt)
        EntryBody(
            insertUiState = viewModel.uiState.insertUiEvent,
            onValueChange = viewModel::updateInsertState,
            onSaveClick = {
                coroutineScope.launch {
                    viewModel.updateProduk() // Panggil Fungsi Update
                    navigateBack()
                }
            },
            modifier = modifier.padding(innerPadding)
        )
    }
}