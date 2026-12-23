# BPR 251 Mobil Uygulama Geliştirme – Ödev 3: Kitaplığım

* **Ders:** BPR 251 Mobil Uygulama Geliştirme
* **Ödev:** Ödev 3 – Kitaplığım (Room 3, DataStore, Open Library)
* **Ad Soyad:** Hayriye Nisa Özkan
* **Öğrenci No:** 250053430
* **GitHub Deposu:** https://github.com/nisaaozkannn/bpr251-odev3-250053430.git

## Uygulama Özellikleri
* **Room 3 (`androidx.room3` + KSP):** Kitap kayıtları yerel SQLite veritabanında (`kitaplik.db`) kalıcı olarak saklanır. İlk açılışta tablo boşsa 8 örnek kitap otomatik yüklenir.
* **Preferences DataStore:** Kullanıcının seçtiği kitap türü filtresi (`secili_tur`) uygulama kapatılıp açılsa bile korunur.
* **Open Library API (Retrofit + Kotlinx Serialization):** Uzak sunucudan kitap arama yapılır, sonuçlar listelenir, sayfa sayısı (1-5000) doğrulamasıyla yerel kitaplığa eklenir ve zaten kayıtlı olan kitaplar `✓ Kitaplığında` olarak işaretlenir.

## Ekran Görüntüleri

| Liste Ekranı | Tür Filtresi (Kalıcı) | Silme Onayı |
| :---: | :---: | :---: |
| ![Liste](ekran_goruntuleri/01_liste.png) | ![Filtre](ekran_goruntuleri/02_filtre_kalici.png) | ![Silme](ekran_goruntuleri/03_detay_silme.png) |

| Open Library Arama | Kitaplığa Eklendi İşareti |
| :---: | :---: |
| ![Arama](ekran_goruntuleri/04_kitap_bul.png) | ![Eklendi](ekran_goruntuleri/05_eklendi_isareti.png) |
