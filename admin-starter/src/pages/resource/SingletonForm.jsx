import { useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { Loader2, Save } from 'lucide-react'
import { PageHeader } from '@/components/common/PageHeader'
import { DataState } from '@/components/common/DataState'
import { Button } from '@/components/ui/button'
import { Field, defaultsFor, valuesFrom } from './Field'
import { useToast, showApiError } from '@/hooks/useToast'
import { SINGLETONS } from '@/features/admin/registry'
import { useSingleton, useUpdateSingleton } from '@/features/admin/hooks'

export default function SingletonForm({ singletonKey }) {
  const cfg = SINGLETONS[singletonKey]
  const toast = useToast()
  const { data, isLoading, isError, error } = useSingleton(cfg.apiName)
  const update = useUpdateSingleton(cfg.apiName)

  const form = useForm({ defaultValues: defaultsFor(cfg.fields) })
  const { control, handleSubmit, reset, formState } = form

  useEffect(() => {
    if (data) reset(valuesFrom(cfg.fields, data))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [data])

  const onSubmit = async (values) => {
    try {
      await update.mutateAsync(values)
      toast.success(`${cfg.title} disimpan`)
    } catch (err) {
      showApiError(err)
    }
  }

  return (
    <div>
      <PageHeader title={cfg.title} description={cfg.description} />
      <DataState isLoading={isLoading} isError={isError} error={error}>
        <form onSubmit={handleSubmit(onSubmit)}>
          <div className="rounded-lg border border-border bg-card p-6">
            <div className="grid grid-cols-1 gap-5 sm:grid-cols-2">
              {cfg.fields.map((f) => (
                <Field key={f.name} field={f} control={control} errors={formState.errors} />
              ))}
            </div>
          </div>
          <div className="mt-4 flex justify-end">
            <Button type="submit" disabled={formState.isSubmitting}>
              {formState.isSubmitting ? <Loader2 className="mr-2 h-4 w-4 animate-spin" /> : <Save className="mr-2 h-4 w-4" />}
              Simpan
            </Button>
          </div>
        </form>
      </DataState>
    </div>
  )
}
