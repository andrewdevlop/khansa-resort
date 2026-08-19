import { Controller } from 'react-hook-form'
import { Label } from '@/components/ui/label'
import { Input } from '@/components/ui/input'
import { Textarea } from '@/components/ui/textarea'
import { Combobox } from '@/components/common/Combobox'
import { ImageUpload } from '@/components/common/ImageUpload'
import { GalleryInput } from '@/components/common/GalleryInput'
import { TagsInput } from '@/components/common/TagsInput'

const BOOL_OPTS = [
  { value: 'true', label: 'Aktif' },
  { value: 'false', label: 'Nonaktif' },
]

// Default form values for a field set.
export function defaultsFor(fields) {
  const o = {}
  for (const f of fields) {
    o[f.name] =
      f.type === 'gallery' || f.type === 'tags' ? [] :
      f.type === 'boolean' ? (f.default ?? true) :
      f.type === 'number' ? null : ''
  }
  return o
}

// Coerce an existing row into form values.
export function valuesFrom(fields, row) {
  const o = {}
  for (const f of fields) {
    let v = row?.[f.name]
    if (f.type === 'gallery' || f.type === 'tags') v = Array.isArray(v) ? v : []
    else if (f.type === 'boolean') v = !!v
    else if (v == null) v = f.type === 'number' ? null : ''
    o[f.name] = v
  }
  return o
}

export function Field({ field, control, errors }) {
  const err = errors?.[field.name]?.message
  const rules = field.required ? { required: `${field.label} wajib diisi` } : {}
  const full = ['textarea', 'gallery'].includes(field.type)
  return (
    <div className={`space-y-1.5 ${full ? 'sm:col-span-2' : ''}`}>
      <Label>{field.label}</Label>
      <Controller
        control={control}
        name={field.name}
        rules={rules}
        render={({ field: f }) => {
          switch (field.type) {
            case 'textarea':
              return <Textarea rows={3} value={f.value ?? ''} onChange={f.onChange} />
            case 'number':
              return <Input type="number" value={f.value ?? ''} onChange={(e) => f.onChange(e.target.value === '' ? null : Number(e.target.value))} />
            case 'boolean':
              return <Combobox value={String(!!f.value)} onValueChange={(v) => f.onChange(v === 'true')} options={BOOL_OPTS} />
            case 'select':
              return <Combobox value={f.value ?? ''} onValueChange={f.onChange} options={field.options || []} placeholder="Pilih…" />
            case 'image':
              return <ImageUpload value={f.value} onChange={f.onChange} />
            case 'gallery':
              return <GalleryInput value={f.value} onChange={f.onChange} />
            case 'tags':
              return <TagsInput value={f.value} onChange={f.onChange} />
            default:
              return <Input value={f.value ?? ''} onChange={f.onChange} className={err ? 'border-destructive' : ''} />
          }
        }}
      />
      {err && <p className="text-xs text-destructive">{err}</p>}
    </div>
  )
}
