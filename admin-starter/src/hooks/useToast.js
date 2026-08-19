import { toast } from 'sonner'

// Wrapper toast bertema (sonner). Warna ikut theme (richColors di provider).
export function useToast() {
  return {
    success: (msg, opts) => toast.success(msg, opts),
    error: (msg, opts) => toast.error(msg, opts),
    info: (msg, opts) => toast(msg, opts),
    warning: (msg, opts) => toast.warning(msg, opts),
  }
}

// Helper map error API → toast (+ return fieldErrors untuk form.setError).
export function showApiError(err, fallback = 'Terjadi kesalahan') {
  toast.error(err?.message || fallback)
  return err?.fieldErrors
}
