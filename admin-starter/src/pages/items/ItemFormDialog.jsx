import { useEffect } from 'react'
import { useForm, Controller } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Loader2 } from 'lucide-react'
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Combobox } from '@/components/common/Combobox'
import { CurrencyInput } from '@/components/common/CurrencyInput'
import { useToast, showApiError } from '@/hooks/useToast'
import { useCreateItem, useUpdateItem } from '@/features/items/hooks'
import { ITEM_CATEGORIES } from '@/features/items/api'

const schema = z.object({
  name: z.string().min(1, 'Nama wajib diisi'),
  category: z.string().min(1, 'Kategori wajib dipilih'),
  price: z.coerce.number().min(0, 'Harga tidak valid'),
  stock: z.coerce.number().int().min(0, 'Stok tidak valid'),
  is_active: z.boolean(),
})

const CATEGORY_OPTS = ITEM_CATEGORIES.map((c) => ({ value: c, label: c }))
const STATUS_OPTS = [
  { value: 'true', label: 'Aktif' },
  { value: 'false', label: 'Nonaktif' },
]

export function ItemFormDialog({ open, onOpenChange, item }) {
  const toast = useToast()
  const createItem = useCreateItem()
  const updateItem = useUpdateItem()
  const isEdit = !!item

  const form = useForm({
    resolver: zodResolver(schema),
    defaultValues: { name: '', category: '', price: 0, stock: 0, is_active: true },
  })
  const { register, handleSubmit, control, reset, setError, formState } = form
  const { errors, isSubmitting } = formState

  useEffect(() => {
    if (open) {
      reset(
        item
          ? {
              name: item.name,
              category: item.category,
              price: Number(item.price) || 0,
              stock: Number(item.stock) || 0,
              is_active: !!item.is_active,
            }
          : { name: '', category: '', price: 0, stock: 0, is_active: true },
      )
    }
  }, [open, item, reset])

  const onSubmit = async (values) => {
    try {
      if (isEdit) await updateItem.mutateAsync({ id: item.id, body: values })
      else await createItem.mutateAsync(values)
      toast.success(isEdit ? 'Item diperbarui' : 'Item ditambahkan')
      onOpenChange(false)
    } catch (err) {
      const fe = showApiError(err)
      if (fe) for (const [k, v] of Object.entries(fe)) setError(k, { message: v })
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{isEdit ? 'Edit Item' : 'Tambah Item'}</DialogTitle>
        </DialogHeader>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div className="space-y-1.5">
            <Label htmlFor="name">Nama</Label>
            <Input id="name" {...register('name')} aria-invalid={!!errors.name} className={errors.name ? 'border-destructive' : ''} />
            {errors.name && <p className="text-xs text-destructive">{errors.name.message}</p>}
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div className="space-y-1.5">
              <Label>Kategori</Label>
              <Controller
                control={control}
                name="category"
                render={({ field }) => (
                  <Combobox
                    value={field.value}
                    onValueChange={field.onChange}
                    options={CATEGORY_OPTS}
                    placeholder="Pilih kategori"
                    aria-invalid={!!errors.category}
                  />
                )}
              />
              {errors.category && <p className="text-xs text-destructive">{errors.category.message}</p>}
            </div>

            <div className="space-y-1.5">
              <Label>Status</Label>
              <Controller
                control={control}
                name="is_active"
                render={({ field }) => (
                  <Combobox
                    value={String(field.value)}
                    onValueChange={(v) => field.onChange(v === 'true')}
                    options={STATUS_OPTS}
                  />
                )}
              />
            </div>

            <div className="space-y-1.5">
              <Label>Harga</Label>
              <Controller
                control={control}
                name="price"
                render={({ field }) => (
                  <CurrencyInput value={field.value} onValueChange={field.onChange} aria-invalid={!!errors.price} />
                )}
              />
              {errors.price && <p className="text-xs text-destructive">{errors.price.message}</p>}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="stock">Stok</Label>
              <Input id="stock" type="number" {...register('stock')} aria-invalid={!!errors.stock} className={errors.stock ? 'border-destructive' : ''} />
              {errors.stock && <p className="text-xs text-destructive">{errors.stock.message}</p>}
            </div>
          </div>

          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
              Batal
            </Button>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
              Simpan
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
