package id.ac.ub.ceklist.fitur_pantau_status.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.DetailStatusTugasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailStatusTugasScreen(
    idTugas: Int,
    onKembali: () -> Unit,
    detailViewModel: DetailStatusTugasViewModel = viewModel()
) {
    val uiState by detailViewModel.uiState.collectAsState()

    // idTugas diterima dari route navigasi, lalu dipakai untuk memanggil API
    LaunchedEffect(idTugas) { detailViewModel.muatDetailTugas(idTugas) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Detail Status Tugas") },
            navigationIcon = { TextButton(onClick = onKembali) { Text("Kembali") } }
        )
    }) { paddingScaffold ->
        Column(
            modifier = Modifier.padding(paddingScaffold).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.pesanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            val tugas = uiState.tugas
            if (uiState.sedangMemuat && tugas == null) {
                CircularProgressIndicator()
            } else if (tugas != null) {
                Text(tugas.judul, style = MaterialTheme.typography.headlineSmall)
                LabelStatusTugas(tugas.status)
                Text("Tenggat: ${tugas.tenggat}")
                Text("Urgensi: ${tugas.urgensi}")
                Text("Catatan: ${tugas.catatan ?: "-"}")
                tugas.waktu_selesai?.let { Text("Diselesaikan pada: $it") }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { detailViewModel.ubahStatusSelesai() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (tugas.selesai == 1) "Batalkan status selesai" else "Tandai sebagai selesai")
                }
            }
        }
    }
}