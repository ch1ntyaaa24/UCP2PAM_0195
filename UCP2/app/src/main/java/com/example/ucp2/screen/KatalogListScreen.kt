package com.example.ucp2.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2.model.Katalog
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogListScreen(
    onAdd: () -> Unit,
    onDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    vm: KatalogViewModel = viewModel()
) {
    val state by vm.list.collectAsState()
    val unauthorized by vm.unauthorized.collectAsState()
    val message by vm.message.collectAsState()
    var query by remember { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<Katalog?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.loadList() }
    LaunchedEffect(unauthorized) { if (unauthorized) onLogout() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Ternak") },
                actions = { TextButton(onClick = { vm.logout(onLogout) }) { Text("Logout") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            // Search (huruf S pada CRUDS)
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    vm.loadList(it)
                },
                label = { Text("Cari hewan...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            when (val s = state) {
                is UiState.Loading, UiState.Idle -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Button(onClick = { vm.loadList(query) }) { Text("Coba lagi") }
                    }
                }
                is UiState.Success -> if (s.data.isEmpty()) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum ada data") }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(s.data, key = { it.id ?: it.hashCode() }) { k ->
                            Card(Modifier.fillMaxWidth().clickable { k.id?.let(onDetail) }) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(k.nama, style = MaterialTheme.typography.titleMedium)
                                        Text("${k.jenis} • Stok ${k.stok}")
                                        Text("Rp ${k.harga.toLong()}")
                                    }
                                    TextButton(onClick = { toDelete = k }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { k ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus data?") },
            text = { Text("${k.nama} akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    k.id?.let { vm.delete(it) }
                    toDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Batal") }
            }
        )
    }
}