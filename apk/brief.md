# PROMPT: Aplikasi Interactive Hotel TV (Android TV) — Kotlin

Gunakan dokumen ini sebagai prompt/brief lengkap untuk membangun aplikasi. Tempel seluruh isi ini ke tool coding (Claude Code, Cursor, dll) atau berikan ke tim developer.

---

## 1. RINGKASAN PROYEK

Buatkan aplikasi **Android TV (Leanback)** menggunakan **Kotlin** untuk sistem **Interactive Hotel Information & Entertainment System** yang tampil di TV kamar hotel. Aplikasi menyambut tamu (splash), lalu menampilkan menu utama seperti sistem hotel pada umumnya (Hotel Profile, Restaurant, Nearby Place, Facility, Room Type, Promo, Event, Settings, WIFI, Vidio.com/OTT).

Untuk tahap ini: **fokus build APK dengan mock data (data dummy lokal)**, tapi arsitektur harus **siap dihubungkan ke backend nyata** dan **semua konten (gambar, teks, menu, layout item) bisa dikustom lewat admin panel** di kemudian hari.

---

## 2. TECH STACK

- **Bahasa:** Kotlin 100%
- **UI:** Jetpack Compose for TV (`androidx.tv:tv-material`, `androidx.tv:tv-foundation`) — atau fallback ke Leanback + View XML jika Compose for TV tidak stabil di environment kalian
- **Arsitektur:** MVVM + Repository Pattern + Clean Architecture (data/domain/presentation)
- **Async:** Kotlin Coroutines + Flow
- **DI:** Hilt (Dagger)
- **Networking (disiapkan, belum dipakai aktif):** Retrofit + OkHttp + Moshi/Gson
- **Local storage/mock:** Room DB (cache) + JSON asset lokal (mock data) + DataStore (config/preferences: hotel code, room number, base URL, token)
- **Image loading:** Coil (support animasi GIF, placeholder, error fallback — penting karena gambar akan datang dari admin/CMS nanti)
- **Video/Ads banner:** ExoPlayer (untuk banner promo berbentuk video) + ViewPager2/Compose Pager untuk carousel gambar statis
- **Navigation:** Navigation Component (Compose Navigation) dengan penanganan **fokus D-pad** khusus TV
- **Background tasks:** WorkManager (untuk nanti sync data dari server, refresh jam/cuaca, dsb.)

---

## 3. ALUR APLIKASI (APP FLOW)

```
[Boot / App Launch]
      │
      ▼
[Splash Screen] ── logo hotel + welcome message + loading indicator
      │
      ▼
┌─────────────────────────────┐
│ Apakah device sudah di-setup?│
└─────────────────────────────┘
   │ Belum                 │ Sudah
   ▼                       ▼
[Setup Wizard]        [Main Menu]
   │
   ▼
[Main Menu]
   │
   ├─▶ Hotel Profile
   ├─▶ Restaurant
   ├─▶ Nearby Place
   ├─▶ Facility
   ├─▶ Room Type
   ├─▶ Promo
   ├─▶ Event
   ├─▶ Settings
   ├─▶ WIFI
   └─▶ Vidio.com (OTT/launch app eksternal)
```

### 3.1 Splash Screen
- Full-screen background (branding hotel, contoh: "ASTON CANGGU")
- Logo hotel di tengah/atas
- Teks welcome, contoh: "Selamat Datang di Kamar 102"
- Progress indicator (loading data mock / cek config)
- Auto-navigate ke Setup Wizard (first launch) atau Main Menu (sudah pernah setup) setelah 2–3 detik

### 3.2 Setup Wizard (Hanya muncul saat first-run / belum ada konfigurasi tersimpan)
Wizard multi-step, dikendalikan D-pad (tombol navigasi remote TV), dengan step:

1. **Pilih Bahasa** (ID/EN, disimpan di DataStore)
2. **Login Admin/Teknisi** (bukan login tamu — ini setup teknisi saat instalasi device):
   - Input: Username, Password (atau PIN 6 digit via numpad on-screen, karena TV tidak punya keyboard fisik)
   - Mock: hardcode kredensial `admin` / `123456` untuk versi mock, tapi buat lewat interface `AuthRepository` agar gampang diganti ke API call asli
3. **Konfigurasi Server/Backend**:
   - Input: Base URL API (contoh: `https://api.hotelname.com`)
   - Input: Hotel Code / Property ID
   - Tombol "Test Connection" (mock: selalu sukses dulu, tapi struktur call harus nyata via Retrofit interface)
4. **Konfigurasi Kamar**:
   - Input: Nomor Kamar (contoh: 102)
   - Pilih Tipe Kamar (dropdown, dari mock data)
5. **Konfigurasi Device**:
   - Device ID (auto-generate dari Android ID, read-only)
   - Nama device (opsional)
6. **Ringkasan & Simpan** → simpan semua ke DataStore/Room → redirect ke Main Menu

> Setup Wizard bisa diakses ulang lewat menu **Settings > Device Setup** dengan proteksi PIN admin.

### 3.3 Main Menu (Home Screen)
Layout mengikuti referensi gambar:

**Header (bar atas):**
- Kiri: Logo hotel (kecil)
- Tengah: `Room {nomor_kamar}` | `{Hari, tanggal}` | `{Provider Signal / N/A}` | `{suhu}°C` | `{jam:menit AM/PM}`
- Semua data ini **live** (jam real-time dari device, tanggal real-time, suhu bisa dari mock/weather API nanti)

**Grid Menu Utama (tombol besar dengan icon, fokus D-pad jelas — highlight border saat focused):**
| Icon | Label | Aksi |
|---|---|---|
| 📺 | TV | Buka daftar channel TV / switch ke input Live TV |
| 🏢 | Hotel Profile | Buka halaman profil hotel |
| 🍽️ | Restaurant | Buka daftar restoran/menu F&B |
| 📍 | Nearby Place | Buka daftar tempat wisata/lokasi sekitar |
| 🧳 | Facility | Buka daftar fasilitas hotel |
| 🏷️ | Promo & Event | Buka halaman gabungan promo aktif dan event hotel (tab/toggle di dalamnya) |
| ⚙️ | Settings | Buka pengaturan (bahasa, WIFI, volume, tentang, setup ulang) |
| 📱 | App | Buka grid aplikasi pihak ketiga (YouTube, Netflix, Vidio, dll) |

> Menu final: **8 item** di grid utama, urutan: **TV** (paling awal) → Hotel Profile → Restaurant → Nearby Place → Facility → **Promo & Event** (digabung) → Settings → App. `Room Type` dihapus. `Vidio.com` digabung ke menu **App**. `WIFI` dipindah jadi sub-section di dalam **Settings**.

**Banner Promo (kanan atas, carousel auto-slide):**
- Menampilkan promo unggulan (contoh: "TUESDAYS 30% OFF SUSHI")
- Auto-rotate tiap 5–8 detik, support gambar statis atau video pendek
- Data dari `PromoRepository` (mock dulu, siap ganti API)

**Ticker berjalan (footer, marquee text):**
- Scroll otomatis: berita politik, olahraga, cuaca, bisnis, promo, dll
- Data dari `NewsTickerRepository` (mock list of string)

**Footer kanan bawah:** Label "Main Menu" (breadcrumb/indicator halaman)

### 3.4 Sub-Screens (semua pakai layout konsisten: header tetap + tombol "Back")
- **TV:** List channel TV (nama channel, nomor channel, logo) yang tersedia di hotel. Aksi pilih channel: switch ke **input HDMI/Tuner TV** (via `Intent` ke input source TV, contoh: `android.intent.action.VIEW` dengan tv input id) atau, jika channel berbasis IPTV/streaming, putar via ExoPlayer. Struktur data: `id, channelName, channelNumber, logoUrl, streamUrl (opsional), inputSourceId (opsional)`
- **Hotel Profile:** Deskripsi hotel, galeri foto, fasilitas unggulan, kontak (telepon, email), jam operasional resepsionis
- **Restaurant:** List restoran (nama, foto, jam buka, lokasi di hotel) → detail restoran (menu makanan jika ada)
- **Nearby Place:** List tempat wisata/tempat penting sekitar hotel (nama, jarak, foto, kategori: wisata/belanja/kesehatan)
- **Facility:** List fasilitas (kolam renang, gym, spa, laundry, dst) dengan jam operasional & foto
- **Promo & Event:** Satu halaman dengan **2 tab/toggle**: "Promo" dan "Event"
  - Tab **Promo**: grid/list promo aktif (judul, deskripsi, gambar, tanggal berlaku)
  - Tab **Event**: list event yang sedang/akan berlangsung (nama, tanggal, lokasi, deskripsi)
  - Default tab yang terbuka: Promo (bisa dikonfigurasi lewat admin nanti)
- **Settings:** Halaman pengaturan dengan beberapa section/tab:
  - **Bahasa** (ID/EN)
  - **WIFI**: Tampilkan SSID & password WiFi hotel/kamar (besar, mudah dibaca dari jarak TV), optional QR code untuk connect
  - **Volume/kecerahan** (jika didukung device)
  - **Tentang aplikasi** (versi, info device)
  - **Setup ulang device** (proteksi PIN admin)
  - **Logout** (kembali ke Setup Wizard)
- **App:** Halaman grid berisi shortcut ke aplikasi pihak ketiga yang terinstall di device TV, contoh: **YouTube, Netflix, Vidio, Disney+, WeTV**, dll.
  - Setiap item app: `name, iconUrl, packageName, launchType (native_app/webview_fallback), deepLinkUrl (opsional)`
  - Logika buka app: cek apakah `packageName` terinstall (`PackageManager`) → jika ya, `launchIntentForPackage`; jika tidak, fallback ke **WebView** ke `deepLinkUrl` atau tampilkan pesan "Aplikasi belum terinstall"
  - Daftar app ini **dikontrol dari admin** (mock: `apps.json`), jadi hotel bisa tambah/kurangi aplikasi streaming yang tersedia di kamar tanpa update APK

---

## 4. ARSITEKTUR & STRUKTUR MODULE (agar siap backend & admin-customizable)

```
app/
 ├─ data/
 │   ├─ local/
 │   │   ├─ mock/            (JSON assets: hotel_profile.json, restaurants.json, dll)
 │   │   ├─ datastore/       (ConfigPreferences: room, hotelCode, baseUrl, token, language)
 │   │   └─ db/              (Room entities untuk cache konten dari server nanti)
 │   ├─ remote/
 │   │   ├─ api/             (Retrofit service interfaces — sudah didefinisikan walau belum dipanggil)
 │   │   └─ dto/             (Data Transfer Objects, sama struktur dengan mock JSON)
 │   └─ repository/
 │       ├─ HotelProfileRepositoryImpl
 │       ├─ RestaurantRepositoryImpl
 │       ├─ PromoRepositoryImpl
 │       ├─ ... (satu repository per domain, dengan interface di domain layer)
 │       └─ (Setiap repository punya data source strategy: 
 │           `if (useMock) localDataSource else remoteDataSource`,
 │           dikontrol oleh 1 flag BuildConfig/DataStore: `DATA_SOURCE_MODE`)
 │
 ├─ domain/
 │   ├─ model/               (Model bersih, tidak tergantung DTO)
 │   └─ repository/          (Interface — kontrak, agar mock ↔ real API tinggal swap implementasi)
 │
 ├─ presentation/
 │   ├─ splash/
 │   ├─ setup/               (wizard multi-step)
 │   ├─ main/                (home/menu grid)
 │   ├─ hotelprofile/
 │   ├─ restaurant/
 │   ├─ nearbyplace/
 │   ├─ facility/
 │   ├─ roomtype/
 │   ├─ promo/
 │   ├─ event/
 │   ├─ settings/
 │   ├─ wifi/
 │   └─ common/              (komponen reusable: MenuButton, HeaderBar, Ticker, BannerCarousel, FocusableCard)
 │
 └─ di/                      (Hilt modules)
```

### Prinsip penting untuk "admin-customizable" di masa depan:
1. **Semua teks label menu, urutan menu, dan visibility menu** diambil dari 1 model `MenuConfig` (list of `MenuItem(id, label, iconUrl/iconRes, route, isEnabled, order)`) — bukan hardcode di UI. Untuk mock, taruh di `menu_config.json`. Nanti admin cukup ubah JSON ini dari CMS/API.
2. **Semua gambar** (background splash, logo hotel, foto restoran, banner promo, dll) diambil via **URL string** dari model, dirender pakai Coil dengan placeholder — supaya nanti tinggal ganti URL dari server tanpa update APK.
3. **Tema warna & branding** (warna aksen, logo) disimpan di model `HotelBranding` yang bisa di-fetch — jangan hardcode warna brand di XML/Compose theme kalau bisa dihindari.
4. **Base URL, Hotel Code, Room Number** tersimpan di DataStore, bisa diubah lewat Setup Wizard (dengan proteksi PIN), dipakai sebagai header/parameter tiap API call nanti (contoh header: `X-Hotel-Code`, `X-Room-Number`, `X-Device-Id`).
5. Buat 1 file `ApiEndpoints.kt` berisi semua path endpoint (`/menu-config`, `/hotel-profile`, `/restaurants`, `/promos`, `/events`, `/facilities`, `/room-types`, `/nearby-places`, `/wifi-info`, `/ticker-news`, `/banner-ads`) — walau belum dipanggil, ini jadi kontrak jelas untuk tim backend.

---

## 5. STRUKTUR MOCK DATA (contoh JSON, taruh di `assets/mock/`)

**menu_config.json**
```json
[
  {"id": "tv", "label": "TV", "icon": "ic_tv", "order": 1, "enabled": true},
  {"id": "hotel_profile", "label": "Hotel Profile", "icon": "ic_hotel_profile", "order": 2, "enabled": true},
  {"id": "restaurant", "label": "Restaurant", "icon": "ic_restaurant", "order": 3, "enabled": true},
  {"id": "nearby_place", "label": "Nearby Place", "icon": "ic_nearby", "order": 4, "enabled": true},
  {"id": "facility", "label": "Facility", "icon": "ic_facility", "order": 5, "enabled": true},
  {"id": "promo_event", "label": "Promo & Event", "icon": "ic_promo_event", "order": 6, "enabled": true},
  {"id": "settings", "label": "Settings", "icon": "ic_settings", "order": 7, "enabled": true},
  {"id": "app", "label": "App", "icon": "ic_apps", "order": 8, "enabled": true}
]
```

> Catatan: `wifi_info.json` tetap ada sebagai sumber data (SSID/password), tapi diakses dari dalam layar **Settings**, bukan dari `menu_config.json` grid utama. Data `promos.json` dan `events.json` tetap dua file terpisah (dua domain data berbeda), hanya **digabung tampilannya** di satu screen `Promo & Event` lewat tab.

**apps.json** (isi menu App — daftar aplikasi streaming/pihak ketiga)
```json
[
  {"id": "youtube", "name": "YouTube", "iconUrl": "https://.../youtube.png", "packageName": "com.google.android.youtube.tv", "launchType": "native_app", "deepLinkUrl": null},
  {"id": "netflix", "name": "Netflix", "iconUrl": "https://.../netflix.png", "packageName": "com.netflix.ninja", "launchType": "native_app", "deepLinkUrl": null},
  {"id": "vidio", "name": "Vidio.com", "iconUrl": "https://.../vidio.png", "packageName": "com.vidio.android", "launchType": "webview_fallback", "deepLinkUrl": "https://www.vidio.com"},
  {"id": "disneyplus", "name": "Disney+", "iconUrl": "https://.../disney.png", "packageName": "com.disney.disneyplus", "launchType": "native_app", "deepLinkUrl": null}
]
```

**hotel_profile.json**
```json
{
  "name": "Aston Canggu",
  "description": "Hotel bintang 4 di jantung Canggu...",
  "phone": "+62-361-xxxxxx",
  "email": "info@astoncanggu.com",
  "checkInTime": "14:00",
  "checkOutTime": "12:00",
  "gallery": ["https://.../lobby.jpg", "https://.../pool.jpg"]
}
```

**tv_channels.json**
```json
[
  {"id": "1", "channelName": "TVRI", "channelNumber": 1, "logoUrl": "https://.../tvri.png", "streamUrl": null, "inputSourceId": "hdmi1"},
  {"id": "2", "channelName": "CNN Indonesia", "channelNumber": 2, "logoUrl": "https://.../cnn.png", "streamUrl": "https://stream.example.com/cnn", "inputSourceId": null}
]
```

**restaurants.json / facilities.json / nearby_places.json / promos.json / events.json**
- Struktur seragam: `id, name, imageUrl, description, openHours (jika relevan), location, tags`

**wifi_info.json**
```json
{"ssid": "AstonCangguGuest", "password": "welcome2025", "qrCodeUrl": "https://.../qr.png"}
```

**ticker_news.json**
```json
["Berita politik terbaru...", "Update olahraga hari ini...", "Prakiraan cuaca...", "Promo spesial minggu ini..."]
```

**banner_ads.json**
```json
[{"id": "1", "type": "image", "url": "https://.../tuesday_promo.jpg", "durationSec": 6}]
```

---

## 6. KEBUTUHAN KHUSUS ANDROID TV

- Tambahkan di `AndroidManifest.xml`: `<uses-feature android:name="android.software.leanback" android:required="true"/>` dan `<category android:name="android.intent.category.LEANBACK_LAUNCHER"/>` pada activity utama
- **Semua elemen interaktif harus focusable** dan punya state visual jelas (border/scale saat focused) — wajib untuk navigasi D-pad remote, tidak boleh mengandalkan sentuhan/klik mouse
- Desain "10-foot UI": ukuran teks & elemen lebih besar dari mobile, padding lebih lega, kontras tinggi (karena dilihat dari jarak jauh)
- Uji navigasi fokus antar tombol grid (harus bisa pindah kiri/kanan/atas/bawah secara logis, tidak nyangkut)
- Banner promo dan ticker **tidak boleh grab focus** dari remote (hanya auto-animasi, non-interaktif)
- Icon-icon menu sebaiknya vector (SVG/Compose Icon) supaya scalable & mudah di-tint sesuai branding

---

## 7. LANGKAH SETUP GRADLE (ringkas)

```kotlin
// build.gradle.kts (module: app)
android {
    defaultConfig {
        // ...
    }
}

dependencies {
    implementation("androidx.tv:tv-foundation:1.0.0-alpha11")
    implementation("androidx.tv:tv-material:1.0.0")
    implementation("com.google.dagger:hilt-android:2.51")
    kapt("com.google.dagger:hilt-compiler:2.51")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    // Room, Coroutines, Navigation-Compose, dst sesuai kebutuhan
}
```

---

## 8. DELIVERABLE TAHAP INI (MOCK-DATA PHASE)

1. APK yang bisa di-install & jalan di emulator Android TV / device Android TV nyata
2. Splash screen berfungsi (2–3 detik lalu redirect)
3. Setup Wizard lengkap (semua input tersimpan ke DataStore, validasi dasar)
4. Main Menu (8 item, urutan: TV, Hotel Profile, Restaurant, Nearby Place, Facility, Promo & Event, Settings, App) sesuai referensi gambar, dengan data dari mock JSON
5. Semua sub-screen bisa dibuka, minimal menampilkan list/detail dari mock data — khusus **TV** uji logika switch input/putar stream, **Promo & Event** pastikan tab-nya berfungsi, **Settings** pastikan section WIFI (SSID/password) muncul di dalamnya, dan **App** uji logika launch-intent/fallback webview
6. Navigasi D-pad berfungsi mulus di semua screen
7. Struktur repository sudah **interface-based**, siap tinggal ganti implementasi ke Retrofit call asli tanpa ubah UI layer

## 9. TAHAP SELANJUTNYA (setelah APK mock ini jadi, di luar scope sekarang)
- Hubungkan repository ke backend/API nyata (tinggal ganti implementasi, ganti flag `DATA_SOURCE_MODE`)
- Bangun admin panel (web) untuk CRUD: menu config, hotel profile, promo, event, banner ads, ticker news, wifi info
- Tambahkan push update konten real-time (WebSocket/FCM) tanpa perlu restart device
- Tambahkan analytics (menu mana yang paling sering dibuka tamu)

---

**Instruksi akhir untuk AI/dev yang mengeksekusi prompt ini:**
Bangun project Android Studio lengkap (Kotlin, Gradle KTS, Hilt, Compose for TV) sesuai struktur di atas. Mulai dari splash → setup wizard → main menu → seluruh sub-screen, dengan mock data JSON seperti contoh di atas. Pastikan seluruh data access melalui Repository interface (bukan langsung baca JSON di UI) agar backend real bisa disambungkan nanti hanya dengan mengganti implementasi repository, tanpa mengubah kode UI.