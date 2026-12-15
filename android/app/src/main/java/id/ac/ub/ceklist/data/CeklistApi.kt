package id.ac.ub.ceklist.data

import retrofit2.http.*
import retrofit2.http.PUT
import retrofit2.http.DELETE

interface CeklistApi {
    @GET("tugas")
    suspend fun getTugas(@Query("status") status: String? = null): List<Tugas>

    @GET("tugas/{id}")
    suspend fun getDetail(@Path("id") id: Int): Tugas

    @PATCH("tugas/{id}/status")
    suspend fun ubahStatus(@Path("id") id: Int, @Body body: UbahStatusRequest): PesanResponse

    // UC-1: Tambah tugas
    @POST("tugas")
    suspend fun tambahTugas(
        @Body body: TambahTugasRequest
    ): TambahTugasResponse

    // UC-1: Edit informasi tugas
    @PUT("tugas/{id}")
    suspend fun editTugas(
        @Path("id") id: Int,
        @Body body: TambahTugasRequest
    ): PesanResponse

    // UC-1: Hapus tugas
    @DELETE("tugas/{id}")
    suspend fun hapusTugas(
        @Path("id") id: Int
    ): PesanResponse

    // UC-3: Rekap jumlah tugas selesai per bulan dalam satu tahun
    @GET("rekap")
    suspend fun getRekap(@Query("tahun") tahun: Int): List<RekapBulanan>
}