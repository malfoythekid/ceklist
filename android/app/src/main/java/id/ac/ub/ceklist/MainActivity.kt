package id.ac.ub.ceklist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.ac.ub.ceklist.fitur_pantau_status.screen.DaftarStatusTugasScreen
import id.ac.ub.ceklist.fitur_pantau_status.screen.DetailStatusTugasScreen
import id.ac.ub.ceklist.ui.theme.CeklistTheme

/** Daftar route navigasi aplikasi. UC-1 dan UC-3 nanti ditambahkan di sini. */
object RuteNavigasi {
    const val PANTAU_STATUS = "pantau_status"
    const val DETAIL_STATUS = "pantau_status/detail/{idTugas}"
    fun detailStatus(idTugas: Int) = "pantau_status/detail/$idTugas"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CeklistTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = RuteNavigasi.PANTAU_STATUS) {

                    // UC-2: daftar status tugas
                    composable(RuteNavigasi.PANTAU_STATUS) {
                        DaftarStatusTugasScreen(
                            onBukaDetailTugas = { idTugas ->
                                navController.navigate(RuteNavigasi.detailStatus(idTugas))
                            }
                        )
                    }

                    // UC-2: detail tugas, idTugas dikirim lewat argumen route
                    composable(
                        route = RuteNavigasi.DETAIL_STATUS,
                        arguments = listOf(navArgument("idTugas") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val idTugas = backStackEntry.arguments?.getInt("idTugas") ?: 0
                        DetailStatusTugasScreen(
                            idTugas = idTugas,
                            onKembali = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}