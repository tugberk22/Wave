# Wave - Harcama ve Birikim Takibi

Kotlin, Jetpack Compose ve Room ile yazılmış Android uygulaması.

## Android Studio ile açma
1. Zip dosyasını bir klasöre çıkar.
2. Android Studio > File > Open > çıkardığın `Wave` klasörünü seç.
3. Alttaki "Gradle Sync" bitene kadar bekle (ilk seferde internetten paket indirir, birkaç dakika sürebilir).
4. Üstteki yeşil ▶ (Run) butonuna bas. Telefon ya da emülatör seç.

## APK üretme
Build > Build App Bundle(s) / APK(s) > Build APK(s).
Hazır olunca sağ altta çıkan "locate" linkine tıkla. Dosya: `app/build/outputs/apk/debug/app-debug.apk`

## Klasör yapısı
- `data` : Room veritabanı tabloları, DAO'lar, repository, ayarlar
- `ui` : Ekranlar (Ana Sayfa, Aylık Özet, Hedefler, Ayarlar, tanıtım, PIN)
- `ui/components` : Ortak kartlar ve grafikler
- `util` : Para formatı ve hesaplamalar
- `notify` : Ödeme hatırlatıcı bildirimi (WorkManager)
- `export` : PDF ve CSV dışa aktarma
