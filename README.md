# Wave - Harcama ve Birikim Takibi

Kotlin, Jetpack Compose ve Room ile yazılmış Android uygulaması.

## Özellikler
- Harcama, gelir, sabit gider ve kategori bütçesi takibi
- Birikim hedefleri ve haftalık, aylık, yıllık özet
- Saate göre selamlama: 05-12 Günaydın, 12-18 İyi günler, 18-22 İyi akşamlar, 22-05 İyi geceler
- Birden fazla profil: her profilin kayıtları, ayarları ve PIN'i ayrıdır
- Ödeme hatırlatıcısı, PIN kilidi, koyu tema, TL/dolar/euro seçeneği
- PDF ve CSV olarak dışa aktarma

## Android Studio ile açma
1. Zip dosyasını bir klasöre çıkar.
2. Android Studio > File > Open > çıkardığın `Wave` klasörünü seç.
3. Alttaki "Gradle Sync" bitene kadar bekle (ilk seferde internetten paket indirir, birkaç dakika sürebilir).
4. Üstteki yeşil ▶ (Run) butonuna bas. Telefon ya da emülatör seç.

## APK üretme
Build > Build App Bundle(s) / APK(s) > Build APK(s).
Hazır olunca sağ altta çıkan "locate" linkine tıkla. Dosya: `app/build/outputs/apk/debug/app-debug.apk`

## Klasör yapısı
- `data` : Room veritabanı tabloları, DAO'lar, repository, ayarlar, profiller
- `ui` : Ekranlar (Ana Sayfa, Aylık Özet, Hedefler, Ayarlar, profiller, karşılama, tanıtım, PIN)
- `ui/components` : Ortak kartlar, form alanları ve grafikler
- `util` : Para formatı, selamlama ve hesaplamalar
- `notify` : Ödeme hatırlatıcı bildirimi (WorkManager)
- `export` : PDF ve CSV dışa aktarma
