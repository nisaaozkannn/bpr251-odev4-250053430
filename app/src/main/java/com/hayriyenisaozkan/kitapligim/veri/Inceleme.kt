package com.hayriyenisaozkan.kitapligim.veri

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

@Keep
data class Inceleme(
    @DocumentId val id: String = "",
    val sahipId: String = "",
    val kitapAdi: String = "",
    val puan: Int = 0,
    val yorum: String = "",
    @ServerTimestamp val olusturmaZamani: Timestamp? = null
)
