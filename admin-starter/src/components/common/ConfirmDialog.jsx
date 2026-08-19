import { createContext, useCallback, useContext, useRef, useState } from 'react'
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog'
import { cn } from '@/lib/utils'

const ConfirmContext = createContext(null)

// Provider global untuk konfirmasi aksi destruktif (wrap shadcn AlertDialog).
export function ConfirmProvider({ children }) {
  const [open, setOpen] = useState(false)
  const [opts, setOpts] = useState({})
  const resolver = useRef(null)

  const confirm = useCallback((options = {}) => {
    setOpts(options)
    setOpen(true)
    return new Promise((resolve) => {
      resolver.current = resolve
    })
  }, [])

  const close = (result) => {
    setOpen(false)
    resolver.current?.(result)
  }

  return (
    <ConfirmContext.Provider value={confirm}>
      {children}
      <AlertDialog open={open} onOpenChange={(v) => !v && close(false)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>{opts.title || 'Konfirmasi'}</AlertDialogTitle>
            <AlertDialogDescription>
              {opts.description || 'Apakah Anda yakin?'}
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel onClick={() => close(false)}>
              {opts.cancelText || 'Batal'}
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => close(true)}
              className={cn(opts.tone === 'danger' && 'bg-destructive text-destructive-foreground hover:bg-destructive/90')}
            >
              {opts.confirmText || 'Ya, lanjutkan'}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </ConfirmContext.Provider>
  )
}

// await confirm({ title, description, tone: 'danger' }) → boolean
export function useConfirm() {
  const ctx = useContext(ConfirmContext)
  if (!ctx) throw new Error('useConfirm harus dipakai di dalam <ConfirmProvider>')
  return ctx
}
