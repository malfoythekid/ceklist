package id.ac.ub.ceklist.data

data class Tugas(
    val id: Int,
    val judul: String,
    val catatan: String?,
    val tenggat: String,
    val urgensi: String,
    val selesai: Int,
    val waktu_selesai: String?,
    val status: String,
    // UC-2: waktu tugas dibuat (kolom dibuat_pada di database), boleh kosong
    val dibuat_pada: String? = null
)

data class UbahStatusRequest(val selesai: Boolean)
data class PesanResponse(val pesan: String)

// UC-1: Request tambah tugas
data class TambahTugasRequest(
    val judul: String,
    val catatan: String?,
    val tenggat: String,
    val urgensi: String
)

// UC-1: Response tambah tugas
data class TambahTugasResponse(
    val id: Int,
    val pesan: String
)

// UC-3: Response rekap jumlah tugas selesai per bulan
data class RekapBulanan(
    val bulan: Int,
    val jumlah_selesai: Int
)