# AppIconChanger — Android'de dinamik uygulama ikonu (Kotlin + Compose)

İki özellik:

1. **Ana uygulama ikonu**: `Klasik` adaptive icon (arka plan + ön plan + Android 13 *themed icon* için monochrome katman).
2. **Doğum günü akışı**: Kullanıcı doğum gününü (sadece gün/ay) girer. Doğum günü olduğu gün uygulama açıldığında
   *"İyi ki doğdun! İstersen uygulama ikonunu değiştir"* diyaloğu çıkar. Kabul ederse launcher ikonu pastalı
   `Doğum Günü` ikonuna geçer, doğum günü bitince kendiliğinden `Klasik` ikona döner.

## Nasıl çalışıyor?

Android'de runtime'da ikon değiştirmenin tek resmi yolu **`<activity-alias>`**:

```
MainActivity            (LAUNCHER intent-filter'ı YOK)
 ├─ .DefaultIconAlias   enabled=true   icon=@mipmap/ic_launcher_default
 └─ .BirthdayIconAlias  enabled=false  icon=@mipmap/ic_launcher_birthday
```

Aynı anda **tam olarak bir** alias açık tutulur; `PackageManager.setComponentEnabledSetting(..., DONT_KILL_APP)`
ile hangisinin açık olduğu değiştirilir.

### Akış

```
Uygulama açılır ──► ProcessLifecycle ON_START ──► doğum günü geçtiyse seçimi Klasik'e geri al
      │
      ▼
MainViewModel: bugün doğum günü mü? bu yıl soruldu mu? ──► evet/hayır ──► diyalog
      │
      ▼ "İkonu değiştir"
DataStore: selectedIcon = Birthday   (launcher'a HENÜZ dokunulmaz)
      │
      ▼ kullanıcı uygulamadan çıkar
ProcessLifecycle ON_STOP ──► AppIconSynchronizer ──► alias'ları değiştir
```

## Best practice kararları

| Karar | Neden |
|---|---|
| **İkon, uygulama arka plana geçince değişir** | Kullanıcının açtığı alias devre dışı kalınca sistem o activity'yi kapatır. Ön planda değiştirmek = uygulama kullanıcının gözü önünde kapanır. |
| **`ProcessLifecycleOwner`** | Activity bazında değil uygulama bazında tek ON_STOP; ekran döndürmede yanlış tetiklenmez (700 ms gecikme). |
| **Seçim DataStore'da, gerçek durum PackageManager'da** | `selectedIcon` (niyet) ve `currentIcon()` (gerçek) ayrı. Process ölse, cihaz yeniden başlasa veya yedekten geri yüklense bile bir sonraki arka plana geçişte durum kendini düzeltir. |
| **`switchTo()` idempotent** | Sadece durumu değişecek alias'lara dokunur; gereksiz `PACKAGE_CHANGED` yayınları ve launcher titremesi olmaz. Yarıda kalmış eski bir geçişi (iki alias açık) da onarır. |
| **Önce aç, sonra kapat / Android 13+'da atomik** | Launcher hiçbir an ikonsuz kalmaz. API 33+ `setComponentEnabledSettings` ile tek çağrıda. |
| **Tüm alias'larda aynı `label`** | İkon değişince uygulama çekmecede yer değiştirmez. |
| **Doğum günü sorusu yılda bir kez** | Reddeden kullanıcıyı her açılışta rahatsız etmeyiz. |
| **Diyalog state'ten türetiliyor (event değil)** | Ekran döndürme / process death sonrası kaybolmaz. |
| **Sadece gün/ay saklanır** | Doğum yılına ihtiyaç yok; gereksiz kişisel veri toplanmaz. |
| **29 Şubat** | Artık yıl olmayan yıllarda 28 Şubat'ta kutlanır (`MonthDay.atYear`). |
| **Saf iş kuralları (`BirthdayRules`) + arayüzler** | `Clock` enjekte ediliyor; tüm mantık Android'siz unit test ile doğrulanıyor. |
| **minSdk 26** | Adaptive icon native; PNG fallback'lere ve `java.time` desugaring'e gerek yok. |

## Proje yapısı

```
app/src/main/java/com/example/appiconchanger/
├── AppIconChangerApp.kt          Application: AppIconSynchronizer'ı ProcessLifecycleOwner'a bağlar
├── AppContainer.kt               Manuel DI (Hilt'e birebir taşınabilir)
├── MainActivity.kt
├── icon/
│   ├── AppIcon.kt                İkon listesi (her biri bir activity-alias)
│   ├── AppIconSwitcher.kt        Arayüz
│   ├── PackageManagerAppIconSwitcher.kt   Gerçek alias değiştirici
│   └── AppIconSynchronizer.kt    Ön/arka plan geçişlerinde seçimi uygular
├── birthday/BirthdayRules.kt     Saf iş kuralları
├── data/                         DataStore tercihleri
└── ui/                           Compose ekranı, ViewModel, ikon önizlemesi
```

## Yeni ikon eklemek

1. `res/drawable/` altına `_background`, `_foreground`, `_monochrome` vektörlerini, `res/mipmap-anydpi/` altına `<adaptive-icon>` ekle.
2. `AndroidManifest.xml`'e `android:enabled="false"` bir `<activity-alias>` ekle (aynı `label`).
3. `AppIcon` enum'una değer ekle → `ui/AppIconPreview.kt`'deki `when` derlenmeyecek, önizlemeyi ekle.

## Test etmek

```bash
./gradlew :app:testDebugUnitTest
```

Elle: uygulamada doğum gününü **bugünün tarihi** olarak seç → diyalog hemen çıkar → *İkonu değiştir* →
ana ekrana dön → ~1 sn sonra launcher'daki ikon pastaya döner.

## Bilinen platform kısıtları

- Bazı launcher'lar (ör. Pixel) alias değişince **ana ekrana sabitlenmiş eski kısayolu kaldırır**; uygulama çekmecesindeki ikon her zaman güncellenir.
- Ayarlar > Uygulamalar ekranı `application` ikonunu gösterir, alias ikonunu değil.
- Android Studio'dan **Run**, manifest'teki varsayılan alias'ı başlatır. Doğum günü ikonu aktifken Run hata verirse
  uygulamayı launcher'dan açın ya da Run configuration'da *Launch: Nothing* seçin.
- Doğum günü ikonu, doğum gününden sonra uygulama **ilk açılıp kapatıldığında** Klasik'e döner. Uygulama hiç açılmasa da
  dönmesi istenirse gece yarısına `WorkManager` işi planlanabilir (o anda uygulama ön planda değilse güvenli).
