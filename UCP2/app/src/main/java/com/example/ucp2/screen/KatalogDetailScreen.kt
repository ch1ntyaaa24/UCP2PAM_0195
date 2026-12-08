package com.example.ucp2.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onUnauthorized: () -> Unit,
    vm: KatalogViewModel = viewModel()
) {
    val state by vm.detail.collectAsState()
    val unauthorized by vm.unauthorized.collectAsState()
    LaunchedEffect(id) { vm.loadDetail(id) }
    LaunchedEffect(unauthorized) { if (unauthorized) onUnauthorized() }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Detail Hewan") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
        )
    }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
                is UiState.Success -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.data.nama, style = MaterialTheme.typography.headlineMedium)
                    Text("Jenis: ${s.data.jenis}")
                    Text("Harga: Rp ${s.data.harga.toLong()}")
                    Text("Stok: ${s.data.stok}")
                    Text("Deskripsi: ${s.data.deskripsi ?: "-"}")
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { onEdit(id) }, modifier = Modifier.fillMaxWidth()) { Text("Edit") }
                }
            }
        }
    }
}