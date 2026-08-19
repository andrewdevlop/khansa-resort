import { useCallback } from 'react'

// Stub RBAC untuk starter: default-nya SEMUA diizinkan.
// Sambungkan ke auth/permission app-mu nanti (mis. baca dari store + cek array).
// Pola dipertahankan supaya gampang di-prompt: `const can = useCan(); can('items.create')`.
export function useCan() {
  return useCallback(() => true, [])
}

export function can() {
  return true
}
