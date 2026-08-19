import { Badge } from '@/components/ui/badge'
import { cn } from '@/lib/utils'

// Map status → warna semantik (pakai token tema, no hardcode hex).
const TONE = {
  // generik
  success: 'bg-success/15 text-success border-success/30',
  warning: 'bg-warning/15 text-warning border-warning/30',
  info: 'bg-info/15 text-info border-info/30',
  danger: 'bg-destructive/15 text-destructive border-destructive/30',
  muted: 'bg-muted text-muted-foreground border-border',
}

// Pemetaan status spesifik domain → tone.
const STATUS_TONE = {
  // leads
  new: 'info', contacted: 'info', consulted: 'warning', qualified: 'warning',
  booked: 'success', closed_won: 'success', closed_lost: 'danger',
  // bookings
  scheduled: 'info', confirmed: 'info', arrived: 'warning', in_progress: 'warning',
  done: 'success', no_show: 'danger', cancelled: 'danger', rescheduled: 'muted',
  // payment / commission
  paid: 'success', partial: 'warning', pending: 'warning', refunded: 'danger',
  approved: 'info', cancelled_: 'danger',
}

const LABELS = {
  closed_won: 'closed won', closed_lost: 'closed lost', in_progress: 'in progress',
  no_show: 'no show',
}

export function StatusBadge({ status, tone, className }) {
  const resolved = tone || STATUS_TONE[status] || 'muted'
  return (
    <Badge variant="outline" className={cn('capitalize', TONE[resolved], className)}>
      {LABELS[status] || String(status || '-').replace(/_/g, ' ')}
    </Badge>
  )
}
