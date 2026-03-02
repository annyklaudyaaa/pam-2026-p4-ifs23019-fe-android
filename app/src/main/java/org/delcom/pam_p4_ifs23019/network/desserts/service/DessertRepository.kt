package org.delcom.pam_p4_ifs23019.network.desserts.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23019.helper.SuspendHelper
import org.delcom.pam_p4_ifs23019.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDessert
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDessertAdd
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDesserts
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseProfile

class DessertRepository(private val dessertApiService: DessertApiService) : IDessertRepository {

    override suspend fun getProfile(): ResponseMessage<ResponseProfile?> {
        return SuspendHelper.safeApiCall {
            dessertApiService.getProfile()
        }
    }

    override suspend fun getAllDesserts(search: String?): ResponseMessage<ResponseDesserts?> {
        return SuspendHelper.safeApiCall {
            dessertApiService.getAllDesserts(search)
        }
    }

    override suspend fun postDessert(
        nama: RequestBody,
        deskripsi: RequestBody,
        bahanUtama: RequestBody,  // Sudah diganti sesuai BE
        kategori: RequestBody,
        file: MultipartBody.Part
    ): ResponseMessage<ResponseDessertAdd?> {
        return SuspendHelper.safeApiCall {
            dessertApiService.postDessert(
                nama = nama,
                deskripsi = deskripsi,
                bahanUtama = bahanUtama, // Menyesuaikan panggian API
                kategori = kategori,
                file = file
            )
        }
    }

    override suspend fun getDessertById(dessertId: String): ResponseMessage<ResponseDessert?> {
        return SuspendHelper.safeApiCall {
            dessertApiService.getDessertById(dessertId)
        }
    }

    override suspend fun putDessert(
        dessertId: String,
        nama: RequestBody,
        deskripsi: RequestBody,
        bahanUtama: RequestBody,  // Sudah diganti sesuai BE
        kategori: RequestBody,
        file: MultipartBody.Part?
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            dessertApiService.putDessert(
                dessertId = dessertId,
                nama = nama,
                deskripsi = deskripsi,
                bahanUtama = bahanUtama, // Menyesuaikan panggilan API
                kategori = kategori,
                file = file
            )
        }
    }

    override suspend fun deleteDessert(dessertId: String): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            dessertApiService.deleteDessert(dessertId)
        }
    }
}