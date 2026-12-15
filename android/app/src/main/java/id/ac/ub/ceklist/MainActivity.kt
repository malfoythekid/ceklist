package id.ac.ub.ceklist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavBackStackEntry
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.ac.ub.ceklist.Screen.BerandaScreen
import id.ac.ub.ceklist.fitur_catat_tugas.screen.CatatTugasScreen
import id.ac.ub.ceklist.fitur_catat_tugas.viewmodel.CatatTugasViewModel
import id.ac.ub.ceklist.fitur_pantau_status.screen.DaftarStatusTugasScreen
import id.ac.ub.ceklist.fitur_pantau_status.screen.DetailStatusTugasScreen
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.PantauStatusViewModel
import id.ac.ub.ceklist.ui.theme.CeklistTheme
import androidx.compose.runtime.collectAsState
import id.ac.ub.ceklist.fitur_catat_tugas.screen.HapusTugasDialog
import id.ac.ub.ceklist.fitur_catat_tugas.viewmodel.HapusTugasViewModel
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.DetailStatusTugasViewModel
import id.ac.ub.ceklist.fitur_rekap_produktivitas.screen.RekapProduktivitasScreen
import id.ac.ub.ceklist.fitur_rekap_produktivitas.viewmodel.RekapProduktivitasViewModel

/** Daftar route navigasi aplikasi. */
object RuteNavigasi {
    const val BERANDA = "beranda"
    const val CATAT_TUGAS = "catat_tugas"
    const val PANTAU_STATUS = "pantau_status"
    const val REKAP_PRODUKTIVITAS = "rekap_produktivitas"
    const val DETAIL_STATUS = "pantau_status/detail/{idTugas}"
    fun detailStatus(idTugas: Int) = "pantau_status/detail/$idTugas"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CeklistTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = RuteNavigasi.BERANDA,
                    // Transisi bawaan Navigation Compose adalah fade 700 ms, terasa lambat.
                    // Animasi dimatikan supaya pindah halaman langsung tampil.
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None },
                    popEnterTransition = { EnterTransition.None },
                    popExitTransition = { ExitTransition.None }
                ) {
                    // UC-1: Beranda dan tambah tugas
                    composable(RuteNavigasi.BERANDA) {

                        var tampilTambahTugas by rememberSaveable {
                            mutableStateOf(false)
                        }

                        val catatViewModel: CatatTugasViewModel = viewModel()

                        val berandaViewModel: PantauStatusViewModel = viewModel()

                        BerandaScreen(
                            onTambahTugas = {
                                catatViewModel.resetFormulir()
                                tampilTambahTugas = true
                            },

                            onPantauTugas = {
                                navController.navigate(
                                    RuteNavigasi.PANTAU_STATUS
                                )
                            },

                            onBukaDetail = { idTugas ->
                                navController.navigate(
                                    RuteNavigasi.detailStatus(idTugas)
                                )
                            },

                            onKeRekap = {
                                navController.navigate(
                                    RuteNavigasi.REKAP_PRODUKTIVITAS
                                ) {
                                    launchSingleTop = true
                                }
                            },

                            berandaViewModel = berandaViewModel
                        )

                        // Menampilkan bottom sheet tambah tugas
                        if (tampilTambahTugas) {

                            CatatTugasScreen(
                                onKembali = {
                                    tampilTambahTugas = false
                                },

                                onBerhasil = {
                                    tampilTambahTugas = false

                                    // Memperbarui daftar tugas
                                    berandaViewModel.muatDaftarTugas()
                                },

                                catatTugasViewModel = catatViewModel
                            )
                        }
                    }

                    // UC-2: daftar status tugas
                    composable(RuteNavigasi.PANTAU_STATUS) { entriPantau ->

                        var tampilTambahTugas by rememberSaveable {
                            mutableStateOf(false)
                        }

                        val catatViewModel: CatatTugasViewModel = viewModel()

                        // ViewModel UC-2 disimpan di entri Beranda (yang selalu ada di back stack),
                        // bukan di entri halaman ini. Jadi saat halaman Tugas dibuka lagi, data lama
                        // langsung tampil (tanpa loading) sambil dimuat ulang di belakang.
                        // key berbeda supaya tidak sama dengan PantauStatusViewModel milik Beranda.
                        val entriBeranda = remember(entriPantau) {
                            navController.getBackStackEntry(RuteNavigasi.BERANDA)
                        }
                        val pantauViewModel: PantauStatusViewModel = viewModel(
                            viewModelStoreOwner = entriBeranda,
                            key = "pantau_status_tugas_saya"
                        )

                        // Selalu muat data terbaru setiap halaman Tugas tampil lagi
                        MuatUlangSaatTampil(entriPantau) {
                            pantauViewModel.muatDaftarTugas()
                        }

                        DaftarStatusTugasScreen(
                            onBukaDetailTugas = { idTugas ->
                                navController.navigate(RuteNavigasi.detailStatus(idTugas))
                            },

                            // Tombol "Beranda" di bar bawah
                            onKeBeranda = {
                                navController.popBackStack(RuteNavigasi.BERANDA, inclusive = false)
                            },

                            // Tombol "Rekap" di bar bawah (UC-3)
                            onKeRekap = {
                                navController.navigate(RuteNavigasi.REKAP_PRODUKTIVITAS) {
                                    popUpTo(RuteNavigasi.BERANDA) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },

                            // Tombol "+" di bar bawah
                            onTambahTugas = {
                                catatViewModel.resetFormulir()
                                tampilTambahTugas = true
                            },

                            pantauStatusViewModel = pantauViewModel
                        )

                        // Bottom sheet tambah tugas (UC-1) juga bisa dibuka dari halaman Tugas
                        if (tampilTambahTugas) {

                            CatatTugasScreen(
                                onKembali = {
                                    tampilTambahTugas = false
                                },

                                onBerhasil = {
                                    tampilTambahTugas = false

                                    // Memperbarui daftar tugas
                                    pantauViewModel.muatDaftarTugas()
                                },

                                catatTugasViewModel = catatViewModel
                            )
                        }
                    }

                    // UC-3: rekap produktivitas bulanan
                    composable(RuteNavigasi.REKAP_PRODUKTIVITAS) {

                        var tampilTambahTugas by rememberSaveable {
                            mutableStateOf(false)
                        }

                        val catatViewModel: CatatTugasViewModel = viewModel()
                        val rekapViewModel: RekapProduktivitasViewModel = viewModel()

                        RekapProduktivitasScreen(
                            onKeBeranda = {
                                navController.popBackStack(RuteNavigasi.BERANDA, inclusive = false)
                            },

                            onKeTugas = {
                                navController.navigate(RuteNavigasi.PANTAU_STATUS) {
                                    popUpTo(RuteNavigasi.BERANDA) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },

                            onTambahTugas = {
                                catatViewModel.resetFormulir()
                                tampilTambahTugas = true
                            },

                            onBukaDetailTugas = { idTugas ->
                                navController.navigate(RuteNavigasi.detailStatus(idTugas))
                            },

                            rekapViewModel = rekapViewModel
                        )

                        // Bottom sheet tambah tugas (UC-1) juga bisa dibuka dari halaman Rekap
                        if (tampilTambahTugas) {
                            CatatTugasScreen(
                                onKembali = {
                                    tampilTambahTugas = false
                                },

                                onBerhasil = {
                                    tampilTambahTugas = false
                                    rekapViewModel.muatRekap()
                                },

                                catatTugasViewModel = catatViewModel
                            )
                        }
                    }

                    // UC-2: detail tugas, idTugas dikirim lewat argumen route
                    // Integrasi Detail Tugas UC-1 dan UC-2
                    composable(
                        route = RuteNavigasi.DETAIL_STATUS,
                        arguments = listOf(
                            navArgument("idTugas") {
                                type = NavType.IntType
                            }
                        )
                    ) { backStackEntry ->

                        val idTugas =
                            backStackEntry.arguments?.getInt("idTugas") ?: 0

                        // Kembali satu layar, tapi hanya sekali. Mencegah layar kosong
                        // kalau tombol kembali ditekan dua kali atau bersamaan dengan hapus.
                        fun kembaliDariDetail() {
                            if (backStackEntry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                                if (!navController.popBackStack()) {
                                    navController.navigate(RuteNavigasi.BERANDA)
                                }
                            }
                        }

                        val detailViewModel: DetailStatusTugasViewModel = viewModel()
                        val catatViewModel: CatatTugasViewModel = viewModel()
                        val hapusViewModel: HapusTugasViewModel = viewModel()

                        val detailState by detailViewModel.uiState.collectAsState()
                        val tugas = detailState.tugas

                        var tampilEdit by rememberSaveable {
                            mutableStateOf(false)
                        }

                        var tampilHapus by rememberSaveable {
                            mutableStateOf(false)
                        }

                        DetailStatusTugasScreen(
                            idTugas = idTugas,

                            onKembali = {
                                kembaliDariDetail()
                            },

                            onEdit = { id ->
                                if (!detailState.sedangMenyimpan &&
                                    !detailState.sedangMemuat) {
                                    tugas?.takeIf { it.id == id }?.let {
                                        catatViewModel.isiFormEdit(it)
                                        tampilEdit = true
                                    }
                                }
                            },

                            onHapus = { id ->
                                if (!detailState.sedangMenyimpan &&
                                    !detailState.sedangMemuat &&
                                    tugas?.id == id) {

                                    hapusViewModel.resetState()
                                    tampilHapus = true
                                }
                            },

                            detailViewModel = detailViewModel
                        )

                        // Formulir Edit tugas
                        if (tampilEdit) {

                            CatatTugasScreen(
                                onKembali = {
                                    tampilEdit = false
                                },

                                onBerhasil = {
                                    tampilEdit = false
                                    detailViewModel.muatDetailTugas(idTugas)
                                },

                                catatTugasViewModel = catatViewModel
                            )
                        }

                        // Dialog konfirmasi Hapus tugas
                        if (tampilHapus && tugas != null) {

                            HapusTugasDialog(
                                idTugas = tugas.id,
                                judulTugas = tugas.judul,

                                onBatal = {
                                    tampilHapus = false
                                },

                                onBerhasil = {
                                    tampilHapus = false
                                    // Tugas sudah tidak ada, jadi tutup halaman detail.
                                    // Daftar/Beranda otomatis memuat ulang saat tampil lagi.
                                    kembaliDariDetail()
                                },

                                hapusTugasViewModel = hapusViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Menjalankan [muat] setiap kali halaman (entri navigasi) kembali aktif (ON_RESUME):
 * saat pertama dibuka, saat kembali dari halaman lain, dan saat aplikasi dibuka lagi dari latar belakang.
 * Dipakai di halaman Tugas Saya (UC-2) supaya selalu menampilkan status tugas terbaru dari server.
 */
@Composable
private fun MuatUlangSaatTampil(entri: NavBackStackEntry, muat: () -> Unit) {
    val muatTerbaru by rememberUpdatedState(muat)
    DisposableEffect(entri) {
        val pengamat = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) muatTerbaru()
        }
        entri.lifecycle.addObserver(pengamat)
        onDispose { entri.lifecycle.removeObserver(pengamat) }
    }
}
