# Hotel TV — Interactive Hotel Information & Entertainment System (Android TV)

Aplikasi **Android TV (Leanback)** berbasis **Kotlin + Jetpack Compose** untuk sistem informasi & hiburan interaktif di TV kamar hotel. Fase ini berjalan sepenuhnya dengan **mock data (JSON lokal)**, namun arsitekturnya sudah **siap disambungkan ke backend nyata** dan **admin-customizable** (menu, teks, gambar, urutan) tanpa mengubah kode UI.

Package: `com.tera.hoteltv` · minSdk 23 · targetSdk 34 · compileSdk 35

---

## Cara Build

Prasyarat: JDK 17, Android SDK (platform 35, build-tools 35), `local.properties` berisi `sdk.dir`.

```bash
./gradlew :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

Install ke emulator/device Android TV:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.tera.hoteltv/.MainActivity
```

> Aplikasi mendeklarasikan `LEANBACK_LAUNCHER` **dan** `LAUNCHER`, jadi bisa diuji di emulator Android TV maupun emulator ponsel biasa.

---

## Alur Aplikasi

```
Splash (2.5s) ──▶ [setup selesai?] ──┬─ belum ─▶ Setup Wizard ─▶ Main Menu ─▶ Sub-screens
                                     └─ sudah ─▶ Welcome Page ─(OK)─▶ Main Menu
```

- **Splash** — logo + welcome + loading, auto-redirect.
- **Welcome Page** (sesuai IPTV spec) — background kamar hotel, "Dear Guest / Welcome to {Hotel}", jam/tanggal/cuaca live, pilih bahasa dengan **◀ ▶**, tekan **OK** untuk masuk Menu Utama. Teks & background dari `app_config.json` (backend-configurable).
- **Setup Wizard (6 langkah)** — Bahasa → Login Teknisi (`admin`/`123456`) → Server (Base URL, Hotel Code, Test Connection) → Kamar (nomor + tipe) → Device (Android ID auto + nama) → Ringkasan & Simpan (ke DataStore).
- **Main Menu (immersive)** — background foto hotel/kolam full-screen (rotasi per waktu: pagi/siang/sore/malam dari `app_config.json`). Top bar transparan: logo + "Selamat datang di {Hotel}, {Tamu}" (kiri), Room + jam digital + tanggal (kanan). Menu = **baris ikon bulat horizontal** di bawah (scroll, ikon focused membesar + highlight emas, label di bawah). Ticker tipis di atas baris ikon. Floating card kontekstual: **Promo Hari Ini** (kiri) & **Restoran** (kanan) dengan shadow/rounded. Item & urutan dari `menu_config.json`.
- **Sub-screens** — TV (switch input / IPTV), Hotel Profile, Restaurant/Facility/Nearby (grid), Promo & Event (tab), App (grid + launch/fallback), Settings (Bahasa, **WIFI**, About, Setup ulang & Logout dengan PIN admin).

---

## Arsitektur (Clean Architecture + MVVM)

```
domain/        model bersih + interface repository (kontrak)
data/
  remote/api   ApiEndpoints + HotelApiService (Retrofit — didefinisikan, dormant)
  remote/dto   DTO (mirror JSON = mirror kontrak backend) + mapper toDomain()
  local/mock   MockDataSource (baca assets/mock/*.json via Moshi)
  local/datastore  ConfigPreferences (DataStore: room, hotelCode, baseUrl, language, dll)
  repository   *Impl — strategi mock↔remote per satu flag
presentation/  splash · setup · main · content · promoevent · tv · app · settings · hotelprofile
  common       komponen reusable (HeaderBar, MenuTile, ContentCard, BannerCarousel, TickerBar, FocusableSurface)
di/            Hilt: AppModule, NetworkModule, RepositoryModule
```

### Kunci "siap backend" & "admin-customizable"
1. **Satu flag menentukan sumber data.** Setiap repository: `if (BuildConfig.USE_MOCK_DATA) mock else api`. Ganti `USE_MOCK_DATA = false` di `app/build.gradle.kts` untuk beralih ke Retrofit — **UI tidak berubah**.
2. **Menu dari data, bukan hardcode.** Grid dibangun dari `menu_config.json` (`id, label, icon, route, order, enabled`). Admin cukup ubah JSON/endpoint `/menu-config`.
3. **Semua gambar via URL + Coil** (placeholder/fallback, dukung GIF) — ganti gambar dari CMS tanpa update APK.
4. **Konfigurasi device di DataStore** — Base URL, Hotel Code, Room, Device ID; disiapkan sebagai header (`X-Hotel-Code`, `X-Room-Number`, `X-Device-Id`) untuk API nanti.
5. **`ApiEndpoints.kt`** memuat seluruh path (`/menu-config`, `/hotel-profile`, `/restaurants`, `/promos`, `/events`, …) sebagai kontrak jelas untuk tim backend.

---

## Mock Data

Semua di `app/src/main/assets/mock/`: `app_config.json` (background image, welcome text, setting PIN,
rolling interval), `menu_config.json`, `apps.json`, `hotel_profile.json`, `tv_channels.json`,
`restaurants.json`, `facilities.json`, `nearby_places.json`, `promos.json`, `events.json`,
`room_types.json`, `wifi_info.json`, `ticker_news.json`, `banner_ads.json`.

Ubah file ini untuk mengganti konten yang tampil (mensimulasikan admin panel).

---

## Android TV / D-pad
- `uses-feature android.software.leanback required=true`, touchscreen `required=false`.
- Semua elemen interaktif fokusable (`FocusableSurface`) dengan visual jelas (border emas + scale saat focused).
- Banner & ticker **non-fokusable** (hanya animasi).
- 10-foot UI: tipografi & padding besar, kontras tinggi, tema gelap.

---

## Tahap Selanjutnya (di luar scope fase mock)
- Implementasi `RemoteDataSource` memanggil `HotelApiService`, set `USE_MOCK_DATA=false`.
- Admin panel (web) untuk CRUD konten.
- Room DB sebagai cache + WorkManager sync + push real-time (FCM/WebSocket).
- Weather API untuk suhu header; analytics penggunaan menu.
