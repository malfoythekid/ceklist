package id.ac.ub.ceklist.data

import retrofit2.http.*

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
}