package id.ac.ub.ceklist.fitur_pantau_status.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.data.Tugas
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.FilterStatusTugas
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.PantauStatusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarStatusTugasScreen(
    onBukaDetailTugas: (idTugas: Int) -> Unit,
    pantauStatusViewModel: PantauStatusViewModel = viewModel()
) {
    val uiState by pantauStatusViewModel.uiState.collectAsState()

    // Muat data setiap kali layar ini tampil (termasuk saat kembali dari halaman detail)
    LaunchedEffect(Unit) { pantauStatusViewModel.muatDaftarTugas() }

    Scaffold(topBar = { TopAppBar(title = { Text("Status Tugas") }) }) { paddingScaffold ->
        Column(Modifier.padding(paddingScaffold).fillMaxSize()) {

            // Baris chip filter: Semua / Belum / Selesai / Overdue
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FilterStatusTugas.entries) { filter ->
                    FilterChip(
                        selected = uiState.filterAktif == filter,
                        onClick = { pantauStatusViewModel.pilihFilter(filter) },
                        label = { Text(filter.label) }
                    )
                }
            }

            when {
                uiState.sedangMemuat -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                uiState.pesanError != null -> Text(
                    text = uiState.pesanError!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
                uiState.daftarTugas.isEmpty() -> Text(
                    text = "Tidak ada tugas pada filter ini.",
                    modifier = Modifier.padding(16.dp)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = uiState.daftarTugas, key = { tugas -> tugas.id }) { tugas ->
                        ItemStatusTugas(
                            tugas = tugas,
                            onCentangSelesai = { pantauStatusViewModel.ubahStatusSelesai(tugas) },
                            onKlikItem = { onBukaDetailTugas(tugas.id) }
                        )
                    }
                }
            }
        }
    }
}

/** Satu baris (ItemView) di dalam LazyColumn. */
@Composable
fun ItemStatusTugas(tugas: Tugas, onCentangSelesai: () -> Unit, onKlikItem: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onKlikItem() }) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = tugas.selesai == 1, onCheckedChange = { onCentangSelesai() })
            Column(Modifier.weight(1f)) {
                Text(tugas.judul, style = MaterialTheme.typography.titleMedium)
                Text("Tenggat: ${tugas.tenggat}", style = MaterialTheme.typography.bodySmall)
            }
            LabelStatusTugas(tugas.status)
        }
    }
}

/** Label berwarna sesuai status dari server: selesai / overdue / belum. */
@Composable
fun LabelStatusTugas(statusDariServer: String) {
    val (teksLabel, warnaLabel) = when (statusDariServer) {
        "selesai" -> "Selesai" to Color(0xFF2E7D32)
        "overdue" -> "Overdue" to Color(0xFFC62828)
        else -> "Belum" to Color(0xFFF9A825)
    }
    Text(teksLabel, color = warnaLabel, style = MaterialTheme.typography.labelLarge)
}