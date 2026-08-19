// Declarative config for every admin module. Generic list/form pages render from this.
// field types: text | textarea | number | boolean | image | gallery | tags | select

const ICON_OPTIONS = [
  'ic_tv', 'ic_hotel_profile', 'ic_restaurant', 'ic_nearby',
  'ic_facility', 'ic_promo_event', 'ic_settings', 'ic_apps',
].map((v) => ({ value: v, label: v }))

const contentBase = (extra = []) => [
  { name: 'name', label: 'Nama', type: 'text', required: true },
  { name: 'image_url', label: 'Gambar', type: 'image' },
  { name: 'description', label: 'Deskripsi', type: 'textarea' },
  { name: 'category', label: 'Kategori (jadi tab)', type: 'text' },
  ...extra,
  { name: 'location', label: 'Lokasi', type: 'text' },
  { name: 'tags', label: 'Tags', type: 'tags' },
  { name: 'sort_order', label: 'Urutan', type: 'number' },
]

const contentCols = (infoKey, infoLabel) => [
  { key: 'image_url', label: '', type: 'thumb' },
  { key: 'name', label: 'Nama', type: 'strong' },
  { key: 'category', label: 'Kategori', type: 'badge' },
  ...(infoKey ? [{ key: infoKey, label: infoLabel }] : []),
]

// ---- List resources ----
export const RESOURCES = {
  restaurants: {
    title: 'Restaurant', apiName: 'restaurants', search: 'Cari restoran...',
    columns: contentCols('open_hours', 'Jam Buka'),
    fields: contentBase([{ name: 'open_hours', label: 'Jam Buka', type: 'text' }]),
  },
  facilities: {
    title: 'Facility', apiName: 'facilities', search: 'Cari fasilitas...',
    columns: contentCols('open_hours', 'Jam Buka'),
    fields: contentBase([{ name: 'open_hours', label: 'Jam Buka', type: 'text' }]),
  },
  nearby: {
    title: 'Nearby Place', apiName: 'nearby', search: 'Cari tempat...',
    columns: contentCols('distance', 'Jarak'),
    fields: contentBase([{ name: 'distance', label: 'Jarak', type: 'text' }]),
  },
  promos: {
    title: 'Promo', apiName: 'promos', search: 'Cari promo...',
    columns: contentCols('valid_until', 'Berlaku s/d'),
    fields: contentBase([{ name: 'valid_until', label: 'Berlaku s/d', type: 'text' }]),
  },
  events: {
    title: 'Event', apiName: 'events', search: 'Cari event...',
    columns: contentCols('date', 'Tanggal'),
    fields: contentBase([{ name: 'date', label: 'Tanggal', type: 'text' }]),
  },
  roomTypes: {
    title: 'Room Type', apiName: 'roomTypes', search: 'Cari tipe kamar...',
    columns: contentCols(null),
    fields: contentBase(),
  },
  menu: {
    title: 'Menu Utama', apiName: 'menu', search: 'Cari menu...',
    columns: [
      { key: 'sort_order', label: 'Urutan' },
      { key: 'label', label: 'Label', type: 'strong' },
      { key: 'slug', label: 'ID' },
      { key: 'icon', label: 'Icon' },
      { key: 'enabled', label: 'Aktif', type: 'bool' },
    ],
    fields: [
      { name: 'label', label: 'Label', type: 'text', required: true },
      { name: 'slug', label: 'ID (slug)', type: 'text', required: true },
      { name: 'icon', label: 'Icon', type: 'select', options: ICON_OPTIONS },
      { name: 'route', label: 'Route', type: 'text' },
      { name: 'sort_order', label: 'Urutan', type: 'number' },
      { name: 'enabled', label: 'Aktif', type: 'boolean' },
    ],
  },
  tvChannels: {
    title: 'TV Channel', apiName: 'tvChannels', search: 'Cari channel...',
    columns: [
      { key: 'channel_number', label: 'No' },
      { key: 'logo_url', label: '', type: 'thumb' },
      { key: 'channel_name', label: 'Nama', type: 'strong' },
      { key: 'stream_url', label: 'Stream URL' },
    ],
    fields: [
      { name: 'channel_name', label: 'Nama Channel', type: 'text', required: true },
      { name: 'channel_number', label: 'Nomor', type: 'number' },
      { name: 'logo_url', label: 'Logo', type: 'image' },
      { name: 'stream_url', label: 'Stream URL (IPTV/HLS)', type: 'text' },
      { name: 'input_source_id', label: 'Input Source (HDMI/Tuner)', type: 'text' },
      { name: 'sort_order', label: 'Urutan', type: 'number' },
    ],
  },
  apps: {
    title: 'App Pihak Ketiga', apiName: 'apps', search: 'Cari app...',
    columns: [
      { key: 'icon_url', label: '', type: 'thumb' },
      { key: 'name', label: 'Nama', type: 'strong' },
      { key: 'package_name', label: 'Package' },
      { key: 'launch_type', label: 'Tipe', type: 'badge' },
    ],
    fields: [
      { name: 'name', label: 'Nama', type: 'text', required: true },
      { name: 'slug', label: 'ID (slug)', type: 'text' },
      { name: 'icon_url', label: 'Icon', type: 'image' },
      { name: 'package_name', label: 'Package Name', type: 'text', required: true },
      {
        name: 'launch_type', label: 'Launch Type', type: 'select',
        options: [{ value: 'native_app', label: 'Native App' }, { value: 'webview_fallback', label: 'WebView Fallback' }],
      },
      { name: 'deep_link_url', label: 'Deep Link / URL', type: 'text' },
      { name: 'sort_order', label: 'Urutan', type: 'number' },
    ],
  },
  banners: {
    title: 'Banner Promo', apiName: 'banners', search: 'Cari banner...',
    columns: [
      { key: 'url', label: '', type: 'thumb' },
      { key: 'title', label: 'Judul', type: 'strong' },
      { key: 'type', label: 'Tipe', type: 'badge' },
      { key: 'duration_sec', label: 'Durasi (s)' },
    ],
    fields: [
      { name: 'title', label: 'Judul', type: 'text' },
      { name: 'url', label: 'Gambar / Video', type: 'image' },
      { name: 'type', label: 'Tipe', type: 'select', options: [{ value: 'image', label: 'Gambar' }, { value: 'video', label: 'Video' }] },
      { name: 'duration_sec', label: 'Durasi (detik)', type: 'number' },
      { name: 'sort_order', label: 'Urutan', type: 'number' },
    ],
  },
  ticker: {
    title: 'Running Text', apiName: 'ticker', search: 'Cari teks...',
    columns: [
      { key: 'sort_order', label: 'Urutan' },
      { key: 'text', label: 'Teks', type: 'strong' },
    ],
    fields: [
      { name: 'text', label: 'Teks Berita', type: 'textarea', required: true },
      { name: 'sort_order', label: 'Urutan', type: 'number' },
    ],
  },
}

// ---- Singleton settings ----
export const SINGLETONS = {
  appConfig: {
    title: 'App Initialization', apiName: 'appConfig',
    description: 'Background, welcome, PIN, dan pengaturan tampilan aplikasi.',
    fields: [
      { name: 'logo_text', label: 'Logo Text (nama hotel di header)', type: 'text' },
      { name: 'guest_name', label: 'Nama Tamu', type: 'text' },
      { name: 'welcome_title', label: 'Welcome Title', type: 'text' },
      { name: 'welcome_subtitle', label: 'Welcome Subtitle', type: 'text' },
      { name: 'setting_pin', label: 'PIN Setting/Launcher Lock', type: 'text' },
      { name: 'rolling_interval_sec', label: 'Interval Banner (detik)', type: 'number' },
      { name: 'launcher_duration_sec', label: 'Durasi Splash (detik)', type: 'number' },
      { name: 'welcome_video_url', label: 'Video Welcome (opsional)', type: 'text' },
      { name: 'background_url', label: 'Background Default', type: 'image' },
      { name: 'background_morning', label: 'Background Pagi', type: 'image' },
      { name: 'background_afternoon', label: 'Background Siang', type: 'image' },
      { name: 'background_evening', label: 'Background Sore', type: 'image' },
      { name: 'background_night', label: 'Background Malam', type: 'image' },
    ],
  },
  hotelProfile: {
    title: 'Hotel Profile', apiName: 'hotelProfile',
    description: 'Profil hotel yang tampil di aplikasi.',
    fields: [
      { name: 'name', label: 'Nama Hotel', type: 'text', required: true },
      { name: 'tagline', label: 'Tagline', type: 'text' },
      { name: 'description', label: 'Deskripsi', type: 'textarea' },
      { name: 'logo_url', label: 'Logo', type: 'image' },
      { name: 'phone', label: 'Telepon', type: 'text' },
      { name: 'email', label: 'Email', type: 'text' },
      { name: 'address', label: 'Alamat', type: 'text' },
      { name: 'check_in_time', label: 'Check-in', type: 'text' },
      { name: 'check_out_time', label: 'Check-out', type: 'text' },
      { name: 'reception_hours', label: 'Jam Resepsionis', type: 'text' },
      { name: 'highlights', label: 'Highlights', type: 'tags' },
      { name: 'gallery', label: 'Galeri Foto', type: 'gallery' },
    ],
  },
  wifi: {
    title: 'WiFi', apiName: 'wifi',
    description: 'SSID & password WiFi yang tampil di menu Settings aplikasi.',
    fields: [
      { name: 'ssid', label: 'SSID', type: 'text', required: true },
      { name: 'password', label: 'Password', type: 'text' },
      { name: 'qr_code_url', label: 'QR Code', type: 'image' },
    ],
  },
}
