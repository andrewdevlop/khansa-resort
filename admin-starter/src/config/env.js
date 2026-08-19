// Semua config dari import.meta.env.VITE_* (lihat .env.example)
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api'

export const env = {
  API_BASE_URL,
  USE_MOCK: String(import.meta.env.VITE_USE_MOCK ?? 'true') === 'true',
  // Origin untuk file statis (/storage/...). Diturunkan dari API base:
  //  dev  → http://localhost:8000  | prod (same-origin) → '' (relatif).
  MEDIA_BASE_URL: API_BASE_URL.replace(/\/api\/?$/, ''),
}
