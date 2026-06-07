# 🎬 Film Keşif Uygulaması

TMDB API kullanılarak Kotlin + Jetpack Compose ile geliştirilmiş Android film uygulaması.

## 📱 Özellikler

- **Ana Sayfa**: Vizyonda, Popüler, En İyi Puanlı ve Yakında olmak üzere 4 grup film
- **Arama**: Debounce (500ms) ile anlık film arama
- **Film Detayı**: Poster, backdrop, açıklama, türler, puan ve süre bilgileri
- **Sonsuz Kaydırma**: Arama sonuçlarında sayfalama desteği
- **Açık/Koyu Mod**: FAB butonu ile anında tema değiştirme

## 🏗️ Mimari

**MVVM (Model-View-ViewModel)**

```
data/
  api/        → Retrofit + TmdbApiService
  model/      → Movie, MovieDetail, Genre veri sınıfları
  repository/ → MovieRepository (hata yönetimi)
viewmodel/    → HomeViewModel, SearchViewModel, DetailViewModel
ui/
  home/       → HomeScreen
  search/     → SearchScreen
  detail/     → DetailScreen
  theme/      → MaterialTheme (açık/koyu)
```

## 📦 Kullanılan Kütüphaneler

| Kütüphane | Amaç |
|-----------|------|
| **Retrofit 2** | REST API istekleri |
| **Gson** | JSON dönüştürücü |
| **OkHttp Logging** | API istek/yanıt loglama |
| **Coil** | Async resim yükleme |
| **Jetpack Navigation** | Ekranlar arası geçiş |
| **Lifecycle ViewModel** | MVVM destek |

## 🚀 Kurulum

1. [TMDB](https://www.themoviedb.org/settings/api) üzerinden ücretsiz API anahtarı alın.
2. `app/build.gradle.kts` dosyasını açın ve şu satırı güncelleyin:
   ```kotlin
   buildConfigField("String", "TMDB_API_KEY", "\"BURAYA_API_KEYINIZI_YAZIN\"")
   ```
3. Projeyi Android Studio'da açın ve çalıştırın.

## 🔌 Kullanılan API Endpoint'leri

| Endpoint | Açıklama |
|----------|----------|
| `/movie/now_playing` | Vizyondaki filmler |
| `/movie/popular` | Popüler filmler |
| `/movie/top_rated` | En iyi puanlı filmler |
| `/movie/upcoming` | Yakında çıkacak filmler |
| `/search/movie` | Film arama |
| `/movie/{id}` | Film detayı |

## ⚙️ Teknik Detaylar

- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 35 (Android 15)
- **Kotlin**: 2.0.0
- **Compose BOM**: 2024.06.00
- **Dil**: Türkçe (API dil parametresi: `tr-TR`)
