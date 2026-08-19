import { useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { Loader2 } from 'lucide-react'
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Button } from '@/components/ui/button'
import { Field, defaultsFor, valuesFrom } from './Field'
import { useToast, showApiError } from '@/hooks/useToast'
import { useCreateResource, useUpdateResource } from '@/features/admin/hooks'

export function ResourceFormDialog({ open, onOpenChange, cfg, row }) {
  const toast = useToast()
  const create = useCreateResource(cfg.apiName)
  const update = useUpdateResource(cfg.apiName)
  const isEdit = !!row

  const form = useForm({ defaultValues: defaultsFor(cfg.fields) })
  const { control, handleSubmit, reset, formState } = form
  const { errors, isSubmitting } = formState

  useEffect(() => {
    if (open) reset(isEdit ? valuesFrom(cfg.fields, row) : defaultsFor(cfg.fields))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, row])

  const onSubmit = async (values) => {
    try {
      if (isEdit) await update.mutateAsync({ id: row.id, body: values })
      else await create.mutateAsync(values)
      toast.success(isEdit ? `${cfg.title} diperbarui` : `${cfg.title} ditambahkan`)
      onOpenChange(false)
    } catch (err) {
      showApiError(err)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[88vh] overflow-y-auto sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>{isEdit ? `Edit ${cfg.title}` : `Tambah ${cfg.title}`}</DialogTitle>
        </DialogHeader>
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {cfg.fields.map((f) => (
              <Field key={f.name} field={f} control={control} errors={errors} />
            ))}
          </div>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>Batal</Button>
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
