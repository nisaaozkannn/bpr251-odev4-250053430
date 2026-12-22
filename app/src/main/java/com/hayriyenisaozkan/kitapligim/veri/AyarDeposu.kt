package com.hayriyenisaozkan.kitapligim.veri

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.ayarDataStore: DataStore<Preferences> by preferencesDataStore(name = "ayarlar")

class AyarDeposu(private val context: Context) {

    companion object {
        val SECILI_TUR_ANAHTARI = stringPreferencesKey("secili_tur")
        const val VARSAYILAN_TUR = "Tumu"
    }

    val seciliTurAkisi: Flow<String> = context.ayarDataStore.data
        .map { tercihler ->
            tercihler[SECILI_TUR_ANAHTARI] ?: VARSAYILAN_TUR
        }

    suspend fun seciliTuruKaydet(yeniTur: String) {
        context.ayarDataStore.edit { tercihler ->
            tercihler[SECILI_TUR_ANAHTARI] = yeniTur
        }
    }
}
