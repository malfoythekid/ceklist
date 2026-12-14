package id.ac.ub.ceklist.fitur_catat_tugas.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.fitur_catat_tugas.viewmodel.HapusTugasViewModel
import id.ac.ub.ceklist.ui.theme.*

@Composable
fun HapusTugasDialog(
    idTugas: Int,
    judulTugas: String,
    onBatal: () -> Unit,
    onBerhasil: () -> Unit,
    hapusTugasViewModel: HapusTugasViewModel = viewModel()
) {
    val uiState by hapusTugasViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val aktif = !uiState.sedangMenghapus && !uiState.berhasil

    // Notifikasi setelah tugas berhasil dihapus
    LaunchedEffect(uiState.berhasil) {
        if (uiState.berhasil) {
            Toast.makeText(
                context,
                "Tugas berhasil dihapus",
                Toast.LENGTH_SHORT
            ).show()

            onBerhasil()
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (aktif) onBatal()
        },

        shape = RoundedCornerShape(24.dp),

        containerColor = CeklistSurface,

        title = {
            Text(
                text = "Hapus tugas?",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText
            )
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Apakah kamu yakin ingin menghapus tugas \"$judulTugas\"? Tugas yang dihapus tidak dapat dikembalikan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText
                )

                // Menampilkan pesan jika penghapusan gagal
                uiState.pesanError?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {
            Button(
                onClick = {
                    hapusTugasViewModel.hapusTugas(idTugas)
                },

                enabled = aktif,

                shape = RoundedCornerShape(50),

                colors = ButtonDefaults.buttonColors(
                    containerColor = PriorityHigh,
                    contentColor = Color.White
                )
            ) {
                if (uiState.sedangMenghapus) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = PriorityHigh,
                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Menghapus...")

                } else {
                    Text("Hapus")
                }
            }
        },

        dismissButton = {
            TextButton(
                onClick = onBatal,
                enabled = aktif
            ) {
                Text(
                    text = "Batal",
                    color = CeklistBlue
                )
            }
        }
    )
}