package id.ac.ub.ceklist.fitur_catat_tugas.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.fitur_catat_tugas.viewmodel.CatatTugasViewModel
import id.ac.ub.ceklist.ui.theme.*
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatTugasScreen(
    onKembali: () -> Unit,
    onBerhasil: () -> Unit,
    catatTugasViewModel: CatatTugasViewModel = viewModel()
) {

    val uiState by catatTugasViewModel.uiState.collectAsState()
    val context = LocalContext.current

    val aktif = !uiState.sedangMenyimpan &&
            !uiState.berhasil

    val sedangMenyimpan by rememberUpdatedState(
        uiState.sedangMenyimpan
    )

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = {
            it != SheetValue.Hidden || !sedangMenyimpan
        }
    )

    // Notifikasi setelah penyimpanan berhasil
    LaunchedEffect(uiState.berhasil) {
        if (uiState.berhasil) {
            Toast.makeText(
                context,
                if (uiState.idEdit == null)
                    "Tugas berhasil ditambahkan"
                else
                    "Tugas berhasil diperbarui",
                Toast.LENGTH_SHORT
            ).show()

            onBerhasil()
        }
    }

    // Formulir muncul dari bawah layar
    ModalBottomSheet(
        onDismissRequest = {
            if (aktif) onKembali()
        },

        sheetState = sheetState,

        containerColor = MaterialTheme.colorScheme.background,

        contentColor = MaterialTheme.colorScheme.onBackground,

        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp
        ),

        scrimColor = Color.Black.copy(alpha = 0.25f),

        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(32.dp)
                    .height(4.dp)
                    .background(
                        MutedText,
                        RoundedCornerShape(50)
                    )
            )
        }

    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // HEADER FORMULIR
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = if (uiState.idEdit == null)
                        "Tugas baru"
                    else
                        "Edit tugas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryText
                )

                Spacer(Modifier.weight(1f))

                TextButton(
                    onClick = onKembali,
                    enabled = aktif,

                    colors = ButtonDefaults.textButtonColors(
                        containerColor = LightBlue,
                        contentColor = CeklistBlue
                    )
                ) {
                    Text("Batal")
                }
            }

            // INPUT JUDUL
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                LabelForm("Judul tugas")

                OutlinedTextField(
                    value = uiState.judul,

                    onValueChange = {
                        catatTugasViewModel.isiJudul(it)
                    },

                    placeholder = {
                        Text(
                            "Masukkan judul",
                            color = MutedText
                        )
                    },

                    textStyle = MaterialTheme.typography.bodyMedium,

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,
                    enabled = aktif,

                    shape = RoundedCornerShape(14.dp),

                    colors = WarnaInput()
                )
            }

            // INPUT DESKRIPSI
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                LabelForm("Deskripsi (opsional)")

                OutlinedTextField(
                    value = uiState.catatan,

                    onValueChange = {
                        catatTugasViewModel.isiCatatan(it)
                    },

                    placeholder = {
                        Text(
                            "Tambahkan catatan",
                            color = MutedText
                        )
                    },

                    textStyle = MaterialTheme.typography.bodyMedium,

                    modifier = Modifier.fillMaxWidth(),

                    minLines = 3,
                    maxLines = 5,
                    enabled = aktif,

                    shape = RoundedCornerShape(14.dp),

                    colors = WarnaInput()
                )
            }

            // TANGGAL DAN WAKTU
            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Pemilihan tanggal
                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    LabelForm("Tanggal")

                    OutlinedButton(
                        onClick = {

                            val kalender = Calendar.getInstance()

                            if (uiState.tanggal.isNotBlank()) {
                                val bagian = uiState.tanggal.split("-")

                                if (bagian.size == 3) {
                                    kalender.set(
                                        bagian[0].toInt(),
                                        bagian[1].toInt() - 1,
                                        bagian[2].toInt()
                                    )
                                }
                            }

                            DatePickerDialog(
                                context,

                                { _, tahun, bulan, hari ->

                                    val tanggal = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        tahun,
                                        bulan + 1,
                                        hari
                                    )

                                    catatTugasViewModel
                                        .pilihTanggal(tanggal)
                                },

                                kalender.get(Calendar.YEAR),
                                kalender.get(Calendar.MONTH),
                                kalender.get(Calendar.DAY_OF_MONTH)

                            ).show()
                        },

                        enabled = aktif,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape = RoundedCornerShape(14.dp),

                        border = BorderStroke(
                            1.dp,
                            CeklistBorder
                        ),

                        contentPadding = PaddingValues(8.dp),

                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CeklistSurface,
                            contentColor = SecondaryText
                        )

                    ) {

                        Text(
                            text = uiState.tanggal.ifBlank {
                                "Pilih tanggal"
                            },

                            style = MaterialTheme.typography.bodySmall,

                            maxLines = 1
                        )
                    }
                }

                // Pemilihan waktu
                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    LabelForm("Waktu")

                    OutlinedButton(
                        onClick = {

                            val kalender = Calendar.getInstance()

                            if (uiState.jam.isNotBlank()) {
                                val bagian = uiState.jam.split(":")

                                if (bagian.size == 2) {
                                    kalender.set(
                                        Calendar.HOUR_OF_DAY,
                                        bagian[0].toInt()
                                    )

                                    kalender.set(
                                        Calendar.MINUTE,
                                        bagian[1].toInt()
                                    )
                                }
                            }

                            TimePickerDialog(
                                context,

                                { _, jam, menit ->

                                    val waktu = String.format(
                                        Locale.US,
                                        "%02d:%02d",
                                        jam,
                                        menit
                                    )

                                    catatTugasViewModel
                                        .pilihJam(waktu)
                                },

                                kalender.get(Calendar.HOUR_OF_DAY),
                                kalender.get(Calendar.MINUTE),
                                true

                            ).show()
                        },

                        enabled = aktif,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape = RoundedCornerShape(14.dp),

                        border = BorderStroke(
                            1.dp,
                            CeklistBorder
                        ),

                        contentPadding = PaddingValues(8.dp),

                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CeklistSurface,
                            contentColor = SecondaryText
                        )

                    ) {

                        Text(
                            text = uiState.jam.ifBlank {
                                "Pilih waktu"
                            },

                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // PEMILIHAN PRIORITAS
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                LabelForm("Prioritas")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(CeklistNeutral)
                        .padding(4.dp)
                        .selectableGroup(),

                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    val daftarPrioritas = listOf(
                        Triple("rendah", "Rendah", PriorityLow),
                        Triple("sedang", "Sedang", PriorityMedium),
                        Triple("tinggi", "Tinggi", PriorityHigh)
                    )

                    daftarPrioritas.forEach { (nilai, label, warna) ->

                        val dipilih = uiState.urgensi == nilai

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (dipilih) warna
                                    else Color.Transparent
                                )
                                .selectable(
                                    selected = dipilih,
                                    enabled = aktif,
                                    role = Role.RadioButton,
                                    onClick = {
                                        catatTugasViewModel
                                            .pilihUrgensi(nilai)
                                    }
                                ),

                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = label,

                                style = MaterialTheme.typography.labelSmall,

                                fontWeight = if (dipilih)
                                    FontWeight.SemiBold
                                else FontWeight.Normal,

                                color = if (
                                    dipilih && nilai != "sedang"
                                ) {
                                    Color.White
                                } else {
                                    PrimaryText
                                }
                            )
                        }
                    }
                }
            }

            // PESAN VALIDASI
            uiState.pesanError?.let { pesan ->

                Text(
                    text = pesan,

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.bodySmall
                )
            }

            // TOMBOL SIMPAN TUGAS
            Button(
                onClick = {
                    catatTugasViewModel.simpanTugas()
                },

                enabled = aktif,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(50),

                colors = ButtonDefaults.buttonColors(
                    containerColor = CeklistBlue,
                    contentColor = Color.White
                )

            ) {

                if (uiState.sedangMenyimpan) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),

                        color = MaterialTheme.colorScheme.primary,

                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Menyimpan...")

                } else {

                    Text(
                        text = if (uiState.idEdit == null)
                            "Simpan tugas"
                        else
                            "Simpan perubahan",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

// Label formulir
@Composable
private fun LabelForm(teks: String) {

    Text(
        text = teks,

        style = MaterialTheme.typography.labelMedium,

        fontWeight = FontWeight.SemiBold,

        color = PrimaryText
    )
}

// Warna input sesuai tema CEKLIST
@Composable
private fun WarnaInput() =
    OutlinedTextFieldDefaults.colors(

        focusedContainerColor = CeklistSurface,

        unfocusedContainerColor = CeklistSurface,

        focusedBorderColor = CeklistBlue,

        unfocusedBorderColor = CeklistBorder,

        focusedTextColor = PrimaryText,

        unfocusedTextColor = PrimaryText,

        cursorColor = CeklistBlue
    )
