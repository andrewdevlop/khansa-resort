import { useEffect } from 'react'
import { QueryClientProvider } from '@tanstack/react-query'
import { Toaster } from 'sonner'
import { queryClient } from '@/lib/queryClient'
import { ConfirmProvider } from '@/components/common/ConfirmDialog'
import { useUiStore } from '@/stores/ui'

// Bungkus semua provider global di sini (query, toast, confirm, theme).
export function Providers({ children }) {
  const theme = useUiStore((s) => s.theme)

  // Sinkronkan class `dark` ke <html> (dark mode = class).
  useEffect(() => {
    const root = document.documentElement
    root.classList.toggle('dark', theme === 'dark')
  }, [theme])

  return (
    <QueryClientProvider client={queryClient}>
      <ConfirmProvider>{children}</ConfirmProvider>
      <Toaster richColors position="top-right" />
    </QueryClientProvider>
  )
}
