package com.hayriyenisaozkan.kitapligim.ag

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryServisi {
    @GET("search.json")
    suspend fun kitapAra(
        @Query("q") sorgu: String,
        @Query("limit") limit: Int = 15
    ): AramaYaniti
}
