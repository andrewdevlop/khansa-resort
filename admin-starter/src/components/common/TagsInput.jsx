import { useState } from 'react'
import { X } from 'lucide-react'
import { Input } from '@/components/ui/input'

// Array-of-strings field (tags, highlights). `value` = string[].
export function TagsInput({ value = [], onChange, placeholder = 'Ketik lalu Enter…' }) {
  const [text, setText] = useState('')
  const list = Array.isArray(value) ? value : []

  const add = () => {
    const t = text.trim()
    if (t && !list.includes(t)) onChange([...list, t])
    setText('')
  }
  const removeAt = (i) => onChange(list.filter((_, idx) => idx !== i))

  return (
    <div className="space-y-2">
      {list.length > 0 && (
        <div className="flex flex-wrap gap-1.5">
          {list.map((t, i) => (
            <span key={i} className="inline-flex items-center gap-1 rounded-full bg-primary/10 px-2.5 py-1 text-xs text-primary">
              {t}
              <button type="button" onClick={() => removeAt(i)} aria-label="Hapus tag">
                <X className="h-3 w-3" />
              </button>
            </span>
          ))}
        </div>
      )}
      <Input
        value={text}
        onChange={(e) => setText(e.target.value)}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ',') {
            e.preventDefault()
            add()
          }
        }}
        onBlur={add}
        placeholder={placeholder}
      />
    </div>
  )
}
