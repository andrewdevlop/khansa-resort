import { useRef, useState } from 'react'
import { Upload, Loader2, ImageIcon } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { uploadFile } from '@/features/admin/api'
import { useToast, showApiError } from '@/hooks/useToast'

// Image field: paste a URL OR upload a file. `value` = url string.
export function ImageUpload({ value, onChange, aspect = 'asp-[16/9]' }) {
  const toast = useToast()
  const inputRef = useRef(null)
  const [busy, setBusy] = useState(false)

  const onFile = async (e) => {
    const file = e.target.files?.[0]
    if (!file) return
    setBusy(true)
    try {
      const { url } = await uploadFile(file)
      onChange(url)
      toast.success('Gambar diupload')
    } catch (err) {
      showApiError(err)
    } finally {
      setBusy(false)
      e.target.value = ''
    }
  }

  return (
    <div className="space-y-2">
      <div className={`relative w-full max-w-xs overflow-hidden rounded-md border border-border bg-muted/40 ${aspect}`}>
        {value ? (
          // eslint-disable-next-line @next/next/no-img-element
          <img src={value} alt="" className="h-full w-full object-cover" onError={(e) => (e.currentTarget.style.opacity = 0.2)} />
        ) : (
          <div className="flex h-full min-h-24 items-center justify-center text-muted-foreground">
            <ImageIcon className="h-8 w-8" />
          </div>
        )}
      </div>
      <div className="flex gap-2">
        <Input value={value || ''} onChange={(e) => onChange(e.target.value)} placeholder="URL gambar atau upload…" />
        <Button type="button" variant="outline" size="icon" onClick={() => inputRef.current?.click()} disabled={busy} aria-label="Upload">
          {busy ? <Loader2 className="h-4 w-4 animate-spin" /> : <Upload className="h-4 w-4" />}
        </Button>
        <input ref={inputRef} type="file" accept="image/*,video/*" hidden onChange={onFile} />
      </div>
    </div>
  )
}
