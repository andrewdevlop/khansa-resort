import { forwardRef } from 'react'
import { Input } from '@/components/ui/input'
import { cn } from '@/lib/utils'

// Format angka → ribuan pakai titik (id-ID): 1000000 → "1.000.000".
function formatDisplay(v) {
  if (v === '' || v === null || v === undefined) return ''
  const digits = String(v).replace(/\D/g, '')
  if (!digits) return ''
  return Number(digits).toLocaleString('id-ID')
}

// Input nominal mata uang. value = number, onValueChange(number).
// Menampilkan pemisah ribuan + prefix "Rp".
export const CurrencyInput = forwardRef(function CurrencyInput(
  { value, onValueChange, prefix = 'Rp', className, ...props },
  ref,
) {
  return (
    <div className="relative">
      <span className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-sm text-muted-foreground">
        {prefix}
      </span>
      <Input
        ref={ref}
        inputMode="numeric"
        className={cn('pl-9', className)}
        value={formatDisplay(value)}
        onChange={(e) => {
          const digits = e.target.value.replace(/\D/g, '')
          onValueChange(digits ? Number(digits) : 0)
        }}
        {...props}
      />
    </div>
  )
})
