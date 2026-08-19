import { Card, CardContent } from '@/components/ui/card'
import * as Icons from 'lucide-react'
import { cn } from '@/lib/utils'

// Kartu statistik dashboard (glass + gradient icon + hover lift).
export function StatCard({ label, value, icon, tone = 'primary', hint }) {
  const Icon = icon ? Icons[icon] : null
  const toneClass = {
    primary: 'gradient-primary text-white shadow-primary/30',
    success: 'bg-success text-success-foreground shadow-success/30',
    warning: 'bg-warning text-warning-foreground shadow-warning/30',
    info: 'bg-info text-info-foreground shadow-info/30',
  }[tone]

  return (
    <Card className="card-hover overflow-hidden">
      <CardContent className="flex items-center gap-4 p-5">
        {Icon && (
          <div className={cn('flex h-12 w-12 shrink-0 items-center justify-center rounded-xl shadow-lg', toneClass)}>
            <Icon className="h-6 w-6" />
          </div>
        )}
        <div className="min-w-0">
          <div className="truncate text-sm font-medium text-muted-foreground">{label}</div>
          <div className="truncate text-2xl font-bold tracking-tight">{value}</div>
          {hint && <div className="truncate text-xs text-muted-foreground">{hint}</div>}
        </div>
      </CardContent>
    </Card>
  )
}
