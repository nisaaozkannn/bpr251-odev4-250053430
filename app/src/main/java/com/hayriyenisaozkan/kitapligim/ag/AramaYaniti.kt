package com.hayriyenisaozkan.kitapligim.ag

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AramaYaniti(
    @SerialName("docs")
    val kitaplar: List<OpenLibraryKitap> = emptyList()
)

@Serializable
data class OpenLibraryKitap(
    @SerialName("key")
    val anahtar: String = "",
    @SerialName("title")
    val baslik: String = "",
    @SerialName("author_name")
    val yazarlar: List<String> = emptyList(),
    @SerialName("first_publish_year")
    val ilkYayinYili: Int? = null,
    @SerialName("cover_i")
    val kapakId: Int? = null,
    @SerialName("number_of_pages_median")
    val medyanSayfa: Int? = null
)
