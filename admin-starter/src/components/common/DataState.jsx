import { Skeleton } from '@/components/ui/skeleton'
import { Button } from '@/components/ui/button'
import { Inbox, AlertTriangle } from 'lucide-react'

// Wrapper state data: loading (skeleton) / error / empty / content.
export function DataState({ isLoading, isError, error, isEmpty, onRetry, emptyText = 'Belum ada data', children, rows = 5 }) {
  if (isLoading) {
    return (
      <div className="space-y-2">
        {Array.from({ length: rows }).map((_, i) => (
          <Skeleton key={i} className="h-12 w-full" />
        ))}
      </div>
    )
  }
  if (isError) {
    return (
      <div className="flex flex-col items-center justify-center gap-3 rounded-lg border border-border bg-card p-10 text-center">
        <AlertTriangle className="h-8 w-8 text-destructive" />
        <p className="text-sm text-muted-foreground">{error?.message || 'Gagal memuat data'}</p>
        {onRetry && (
          <Button variant="outline" size="sm" onClick={onRetry}>
            Coba lagi
          </Button>
        )}
      </div>
    )
  }
  if (isEmpty) {
    return (
      <div className="flex flex-col items-center justify-center gap-2 rounded-lg border border-dashed border-border p-10 text-center">
        <Inbox className="h-8 w-8 text-muted-foreground" />
        <p className="text-sm text-muted-foreground">{emptyText}</p>
      </div>
    )
  }
  return children
}
