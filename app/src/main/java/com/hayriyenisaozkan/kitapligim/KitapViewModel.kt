package com.hayriyenisaozkan.kitapligim

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hayriyenisaozkan.kitapligim.ag.AgIstemcisi
import com.hayriyenisaozkan.kitapligim.ag.AramaDurumu
import com.hayriyenisaozkan.kitapligim.ag.OpenLibraryKitap
import com.hayriyenisaozkan.kitapligim.veri.AyarDeposu
import com.hayriyenisaozkan.kitapligim.veri.KitapKaydi
import com.hayriyenisaozkan.kitapligim.veri.VeritabaniSaglayici
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

data class KitapListesiDurumu(
    val kitaplar: List<KitapKaydi> = emptyList(),
    val seciliTur: String = AyarDeposu.VARSAYILAN_TUR
)

class KitapViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = VeritabaniSaglayici.veritabaniGetir(application).kitapDao()
    private val ayarDeposu = AyarDeposu(application)

    val kitapTurleri = listOf(
        "Tumu",
        "Roman",
        "Bilim Kurgu",
        "Tarih",
        "Felsefe",
        "Psikoloji",
        "Biyografi",
        "Klasik"
    )

    val listeDurumu: StateFlow<KitapListesiDurumu> = combine(
        dao.tumKitaplariGetir(),
        ayarDeposu.seciliTurAkisi
    ) { tumKitaplar, seciliTur ->
        val filtrelenmis = if (seciliTur == AyarDeposu.VARSAYILAN_TUR) {
            tumKitaplar
        } else {
            tumKitaplar.filter { it.tur == seciliTur }
        }
        KitapListesiDurumu(
            kitaplar = filtrelenmis,
            seciliTur = seciliTur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KitapListesiDurumu()
    )

    val tumKayitliAnahtarlar: StateFlow<Set<String>> = combine(
        dao.tumKitaplariGetir(),
        ayarDeposu.seciliTurAkisi
    ) { tumKitaplar, _ ->
        tumKitaplar.mapNotNull { it.openLibraryAnahtari }.toSet()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    private val _aramaDurumu = MutableStateFlow<AramaDurumu>(AramaDurumu.Bekliyor)
    val aramaDurumu: StateFlow<AramaDurumu> = _aramaDurumu.asStateFlow()

    init {
        Log.d("ODEV", "BPR251 Odev 3 | Hayriye Nisa Ozkan | 250053430")
        ornekKitaplariYukle()
    }

    private fun ornekKitaplariYukle() {
        viewModelScope.launch {
            if (dao.kitapSayisi() == 0) {
                val ornekler = listOf(
                    KitapKaydi(ad = "Suc ve Ceza", yazar = "Fyodor Dostoyevski", tur = "Klasik", sayfaSayisi = 687, okunanSayfa = 687, puan = 5),
                    KitapKaydi(ad = "1984", yazar = "George Orwell", tur = "Bilim Kurgu", sayfaSayisi = 352, okunanSayfa = 210, puan = 5),
                    KitapKaydi(ad = "Kurk Mantolu Madonna", yazar = "Sabahattin Ali", tur = "Roman", sayfaSayisi = 160, okunanSayfa = 160, puan = 5),
                    KitapKaydi(ad = "Dune", yazar = "Frank Herbert", tur = "Bilim Kurgu", sayfaSayisi = 712, okunanSayfa = 340, puan = 4),
                    KitapKaydi(ad = "Sapiens", yazar = "Yuval Noah Harari", tur = "Tarih", sayfaSayisi = 412, okunanSayfa = 150, puan = 4),
                    KitapKaydi(ad = "Sofie'nin Dunyasi", yazar = "Jostein Gaarder", tur = "Felsefe", sayfaSayisi = 592, okunanSayfa = 0, puan = null),
                    KitapKaydi(ad = "Insanin Anlam Arayisi", yazar = "Viktor Frankl", tur = "Psikoloji", sayfaSayisi = 168, okunanSayfa = 168, puan = 5),
                    KitapKaydi(ad = "Simyaci", yazar = "Paulo Coelho", tur = "Roman", sayfaSayisi = 184, okunanSayfa = 90, puan = 4)
                )
                dao.topluEkle(ornekler)
            }
        }
    }

    fun seciliTuruDegistir(yeniTur: String) {
        viewModelScope.launch {
            ayarDeposu.seciliTuruKaydet(yeniTur)
        }
    }

    fun kitapEkle(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.ekle(kitap)
        }
    }

    fun kitapGuncelle(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.guncelle(kitap)
        }
    }

    fun kitapSil(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.sil(kitap)
        }
    }

    fun openLibraryAra(sorgu: String) {
        val temizSorgu = sorgu.trim()
        if (temizSorgu.length < 2) {
            _aramaDurumu.value = AramaDurumu.Hata("Lutfen en az 2 karakter girin.")
            return
        }
        viewModelScope.launch {
            _aramaDurumu.value = AramaDurumu.Yukleniyor
            try {
                val yanit = AgIstemcisi.servis.kitapAra(temizSorgu)
                _aramaDurumu.value = AramaDurumu.Basarili(yanit.kitaplar)
            } catch (e: IOException) {
                _aramaDurumu.value = AramaDurumu.Hata("Ag baglantisi kurulamadi. Internetinizi kontrol edin.")
            } catch (e: HttpException) {
                _aramaDurumu.value = AramaDurumu.Hata("Sunucu hatasi olustu (Kod: ${e.code()}).")
            } catch (e: SerializationException) {
                _aramaDurumu.value = AramaDurumu.Hata("Sunucudan gelen veri okunamadi.")
            } catch (e: Exception) {
                _aramaDurumu.value = AramaDurumu.Hata("Beklenmeyen bir hata olustu.")
            }
        }
    }

    fun aramayiSifirla() {
        _aramaDurumu.value = AramaDurumu.Bekliyor
    }

    fun openLibraryKitabiKaydet(
        uzakKitap: OpenLibraryKitap,
        tur: String,
        sayfaSayisi: Int,
        sonucMesaji: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (uzakKitap.anahtar.isNotBlank()) {
                val mevcut = dao.openLibraryAnahtariIleBul(uzakKitap.anahtar)
                if (mevcut != null) {
                    sonucMesaji("Bu kitap zaten kitapliginizda kayitli.")
                    return@launch
                }
            }
            val yeniKitap = KitapKaydi(
                ad = uzakKitap.baslik.ifBlank { "Isimsiz Kitap" },
                yazar = uzakKitap.yazarlar.firstOrNull() ?: "Bilinmeyen Yazar",
                tur = tur,
                sayfaSayisi = sayfaSayisi,
                okunanSayfa = 0,
                puan = null,
                openLibraryAnahtari = uzakKitap.anahtar.ifBlank { null }
            )
            dao.ekle(yeniKitap)
            sonucMesaji("Kitap kitapliginiza eklendi.")
        }
    }
}
