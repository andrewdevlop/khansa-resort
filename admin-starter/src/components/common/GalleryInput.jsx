import { useRef, useState } from 'react'
import { Upload, Loader2, X, Plus } from 'lucide-react'
import { Input } from '@/components/ui/input'
import { Button } from '@/components/ui/button'
import { uploadFile } from '@/features/admin/api'
import { useToast, showApiError } from '@/hooks/useToast'

// Array-of-image-URLs field (hotel gallery). `value` = string[].
export function GalleryInput({ value = [], onChange }) {
  const toast = useToast()
  const inputRef = useRef(null)
  const [url, setUrl] = useState('')
  const [busy, setBusy] = useState(false)
  const list = Array.isArray(value) ? value : []

  const add = (u) => u && onChange([...list, u])
  const removeAt = (i) => onChange(list.filter((_, idx) => idx !== i))

  const onFile = async (e) => {
    const files = Array.from(e.target.files || [])
    if (!files.length) return
    setBusy(true)
    try {
      const urls = []
      for (const f of files) urls.push((await uploadFile(f)).url)
      onChange([...list, ...urls])
      toast.success(`${urls.length} gambar diupload`)
    } catch (err) {
      showApiError(err)
    } finally {
      setBusy(false)
      e.target.value = ''
    }
  }

  return (
    <div className="space-y-3">
      {list.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {list.map((u, i) => (
            <div key={i} className="group relative h-20 w-28 overflow-hidden rounded-md border border-border">
              <img src={u} alt="" className="h-full w-full object-cover" />
              <button
                type="button"
                onClick={() => removeAt(i)}
                className="absolute right-1 top-1 rounded bg-black/60 p-0.5 text-white opacity-0 transition group-hover:opacity-100"
                aria-label="Hapus"
              >
                <X className="h-3.5 w-3.5" />
              </button>
            </div>
          ))}
        </div>
      )}
      <div className="flex gap-2">
        <Input value={url} onChange={(e) => setUrl(e.target.value)} placeholder="Tempel URL lalu +" />
        <Button type="button" variant="outline" size="icon" onClick={() => { add(url); setUrl('') }} aria-label="Tambah URL">
          <Plus className="h-4 w-4" />
        </Button>
        <Button type="button" variant="outline" size="icon" onClick={() => inputRef.current?.click()} disabled={busy} aria-label="Upload">
          {busy ? <Loader2 className="h-4 w-4 animate-spin" /> : <Upload className="h-4 w-4" />}
        </Button>
        <input ref={inputRef} type="file" accept="image/*" multiple hidden onChange={onFile} />
      </div>
    </div>
  )
}
