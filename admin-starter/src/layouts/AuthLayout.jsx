import { Outlet } from 'react-router-dom'

// Layout buat halaman auth (login, dll). Dipakai kalau PRD ada autentikasi.
export default function AuthLayout() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-background p-4">
      <div className="w-full max-w-sm rounded-lg border border-border bg-card p-6">
        <Outlet />
      </div>
    </div>
  )
}
