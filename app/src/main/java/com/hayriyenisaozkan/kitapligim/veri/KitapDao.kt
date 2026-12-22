package com.hayriyenisaozkan.kitapligim.veri

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KitapDao {

    @Query("SELECT * FROM kitaplar ORDER BY ad ASC")
    fun tumKitaplariGetir(): Flow<List<KitapKaydi>>

    @Query("SELECT COUNT(*) FROM kitaplar")
    suspend fun kitapSayisi(): Int

    @Query("SELECT * FROM kitaplar WHERE openLibraryAnahtari = :anahtar LIMIT 1")
    suspend fun openLibraryAnahtariIleBul(anahtar: String): KitapKaydi?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun ekle(kitap: KitapKaydi)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun topluEkle(kitaplar: List<KitapKaydi>)

    @Update
    suspend fun guncelle(kitap: KitapKaydi)

    @Delete
    suspend fun sil(kitap: KitapKaydi)
}

