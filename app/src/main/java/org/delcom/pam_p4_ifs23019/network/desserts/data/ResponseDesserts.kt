package org.delcom.pam_p4_ifs23019.network.desserts.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseDesserts (
    val desserts: List<ResponseDessertData>
)

@Serializable
data class ResponseDessert (
    val dessert: ResponseDessertData
)

@Serializable
data class ResponseDessertAdd (
    val dessertId: String
)

@Serializable
data class ResponseDessertData(
    val id: String,
    val nama: String,
    val deskripsi: String,
    val bahanUtama: String,
    val kategori: String,
    val createdAt: String,
    val updatedAt: String
)