# Arta Hotel IPTV — Backend & Content API

Express + PostgreSQL (Sequelize) yang menyajikan:
- **Public Content API** untuk aplikasi Android TV (cocok dengan `ApiEndpoints.kt`).
- **Admin API** (CRUD + upload gambar + auth JWT) yang dipakai dashboard React (`../admin-starter`).

## Prasyarat
- Node 18+ (dites di Node 26), PostgreSQL 12+.

## Setup
```bash
cd server
cp .env.example .env          # sesuaikan DB_USER/DB_PASSWORD/DB_NAME
npm install
npm run db:create             # buat database (kalau belum ada)
npm run db:migrate            # buat tabel
npm run db:seed               # isi data awal (dibaca dari mock JSON APK)
npm start                     # http://localhost:4000
```
`npm run db:reset` = undo semua → migrate → seed ulang. `npm run dev` = auto-reload (nodemon).

Login admin default: **admin / admin123** (ubah di `.env` sebelum seed).

## Struktur
```
server/
├── config/config.js          koneksi Sequelize (dari .env)
├── migrations/               skema tabel (sequelize-cli)
├── seeders/                  seed dari apk/app/.../assets/mock/*.json
├── uploads/                  media hasil upload (disajikan di /uploads)
└── src/
    ├── models/index.js       model Sequelize
    ├── entities.js           config resource admin + mapper ke bentuk DTO app
    ├── routes/publicApi.js   endpoint yang dikonsumsi APK
    ├── routes/auth.js        POST /api/auth/login → JWT
    ├── routes/admin.js       CRUD generik + singleton + upload + dashboard (JWT)
    ├── middleware/auth.js    verifikasi Bearer token
    └── app.js / server.js
```

## Endpoint

### Public (dipakai Android TV) — `GET /api/...`
`app-config`, `menu-config`, `hotel-profile`, `tv-channels`, `restaurants`, `facilities`,
`nearby-places`, `promos`, `events`, `room-types`, `apps`, `wifi-info`, `ticker-news`, `banner-ads`.
Bentuk JSON = persis DTO yang diharapkan APK.

### Admin (butuh `Authorization: Bearer <token>`)
- `POST /api/auth/login` → `{ token }`
- `GET/POST /api/admin/resources/:name`, `PUT/DELETE /api/admin/resources/:name/:id`
  (name: `menu, tvChannels, apps, banners, ticker, restaurants, facilities, nearby, promos, events, roomTypes`)
- `GET/PUT /api/admin/singletons/:name` (name: `appConfig, hotelProfile, wifi`)
- `POST /api/admin/upload` (multipart `file`) → `{ url }` — **semua gambar/bg bisa diganti dari sini**
- `GET /api/admin/dashboard` → jumlah konten

## Ganti gambar / background
Semua field gambar (background app per waktu, logo, foto konten, QR wifi, icon app, banner) bisa
di-upload lewat dashboard → tersimpan di `uploads/` → URL absolut dikembalikan → langsung dipakai APK.
Agar TV bisa mengakses gambar, set `PUBLIC_BASE_URL` di `.env` ke alamat server yang terjangkau TV
(mis. `http://192.168.1.10:4000`).

## Koneksi dengan APK
- Emulator Android: base URL = `http://10.0.2.2:4000/api/` (default APK).
- Device fisik / TV: base URL = `http://<IP-server>:4000/api/` — diisi di **Setup Wizard** aplikasi.
- APK menyimpan data ke disk setelah sync → tetap jalan offline (kecuali TV channel yang butuh koneksi live).
