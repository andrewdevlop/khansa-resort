# 📺 Hotel TV — Interactive Hotel IPTV System

A full interactive information & entertainment system for hotel-room TVs: an Android TV app the guest sees, a backend API, and an admin dashboard staff use to manage everything shown on it — hotel profile, restaurants, promos, events, facilities, TV channels, WiFi info, and more, all without ever re-publishing the APK.

## Three parts, one system

| Folder | What it is | Stack |
|---|---|---|
| [`apk/`](apk/) | The Android TV app running in the guest room | Kotlin, Jetpack Compose for TV, Hilt, Retrofit, DataStore |
| [`server/`](server/) | Content API (consumed by the TV) + Admin API (consumed by the dashboard) | Node/Express, PostgreSQL, Sequelize |
| [`admin-starter/`](admin-starter/) | Admin dashboard — content CRUD + image upload | React + Vite, Tailwind + shadcn/ui, TanStack Query |

```
Admin (browser) ──► admin-starter ──► server (Admin API, JWT) ──► PostgreSQL
                                            │
Android TV (apk) ◄── server (Public API) ◄──┘
     └─ caches to disk → keeps working OFFLINE (except live TV channels)
```

Every piece of content the TV shows — background images per time of day, welcome text, menu items and their order, restaurant/facility/promo/event listings, WiFi SSID/password, third-party app shortcuts — is driven by data from the server, editable from the dashboard. The APK itself never needs to be rebuilt to change what's on screen.

## Running it end-to-end

**1. Backend**
```bash
cd server
cp .env.example .env       # set DB credentials & PUBLIC_BASE_URL
npm install && npm run db:create && npm run db:migrate && npm run db:seed
npm start                  # http://localhost:4000  (default admin login: admin / admin123)
```

**2. Admin dashboard**
```bash
cd admin-starter
cp .env.example .env        # VITE_API_BASE_URL=http://localhost:4000/api
npm install && npm run dev  # http://localhost:5173
```

**3. TV app**
- Build: `cd apk && ./gradlew :app:assembleDebug` — or install the prebuilt release APK if you have one.
- First launch → **Setup Wizard** → technician login `admin`/`123456` → set **Base URL** to `http://<server-IP>:4000/api/` (emulator: `http://10.0.2.2:4000/api/`) → save.
- After the first sync, content is cached on-device — the app stays usable **offline** (live TV channels are the one thing that still needs a live connection).
- `apk/app/build.gradle.kts` → `USE_MOCK_DATA`: `false` uses the live server + offline cache, `true` runs entirely on the bundled mock JSON (standalone demo, no backend needed).

See each subfolder's own README for details: [`apk/README.md`](apk/README.md) (architecture, build/install, mock data), [`server/README.md`](server/README.md) (endpoints, DB setup, connecting the APK).

## What's manageable from the dashboard

Every module the app exposes: **App Initialization** (time-of-day backgrounds, welcome text, admin PIN, refresh interval), **Main Menu**, **Banners**, **Running Text/Ticker**, **TV Channels**, **Third-party Apps**, **Hotel Profile**, **WiFi**, **Restaurants**, **Facilities**, **Nearby Places**, **Promos**, **Events**, **Room Types**. Every image and background is replaceable — upload a file or paste a URL.

## Signing the release build

`apk/app/build.gradle.kts` reads release-signing credentials from `apk/app/keystore.properties`, which is **git-ignored** (see `keystore.properties.example` for the format). Without that file present, the release build type simply skips signing config — provide your own keystore and properties file to produce a signed release APK.

## Project structure

```
apk/            # Android TV app (Clean Architecture + MVVM)
  app/src/main/assets/mock/   # mock JSON — simulates the admin panel for standalone/demo runs
server/
  src/routes/publicApi.js     # endpoints consumed by the APK
  src/routes/admin.js         # CRUD + upload + dashboard endpoints (JWT-protected)
  migrations/, seeders/       # Sequelize schema + initial content (seeded from apk's mock JSON)
admin-starter/
  src/features/<x>/           # one API+hooks module per content type
  src/pages/<x>/               # list/form pages per content type
```

## License

MIT
