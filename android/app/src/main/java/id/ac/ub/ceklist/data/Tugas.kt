package id.ac.ub.ceklist.data

data class Tugas(
    val id: Int,
    val judul: String,
    val catatan: String?,
    val tenggat: String,
    val urgensi: String,
    val selesai: Int,
    val waktu_selesai: String?,
    val status: String
)

data class UbahStatusRequest(val selesai: Boolean)
data class PesanResponse(val pesan: String)