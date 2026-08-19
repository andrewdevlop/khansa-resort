import { PageHeader } from '@/components/common/PageHeader'
import { StatCard } from '@/components/common/StatCard'
import { DataState } from '@/components/common/DataState'
import { useDashboard } from '@/features/admin/hooks'

const CARDS = [
  { key: 'menu', label: 'Menu Utama', icon: 'LayoutGrid', tone: 'primary' },
  { key: 'tvChannels', label: 'TV Channel', icon: 'Tv', tone: 'info' },
  { key: 'apps', label: 'App Pihak Ketiga', icon: 'AppWindow', tone: 'warning' },
  { key: 'content', label: 'Total Konten', icon: 'LayoutList', tone: 'success' },
  { key: 'banners', label: 'Banner Promo', icon: 'GalleryHorizontalEnd', tone: 'primary' },
  { key: 'ticker', label: 'Running Text', icon: 'ScrollText', tone: 'info' },
]

const TYPE_LABEL = {
  restaurant: 'Restaurant', facility: 'Facility', nearby: 'Nearby Place',
  promo: 'Promo', event: 'Event', room_type: 'Room Type',
}

export default function Dashboard() {
  const { data, isLoading, isError, error } = useDashboard()

  return (
    <div>
      <PageHeader title="Dashboard" description="Ringkasan konten IPTV Arta Hotel." />
      <DataState isLoading={isLoading} isError={isError} error={error}>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {CARDS.map((c) => (
            <StatCard key={c.key} label={c.label} value={data?.[c.key] ?? 0} icon={c.icon} tone={c.tone} />
          ))}
        </div>

        <div className="mt-6 rounded-lg border border-border bg-card p-6">
          <div className="mb-4 text-sm font-semibold">Konten per Kategori</div>
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            {Object.entries(TYPE_LABEL).map(([k, label]) => (
              <div key={k} className="rounded-lg border border-border bg-muted/30 p-4 text-center">
                <div className="text-2xl font-bold">{data?.byType?.[k] ?? 0}</div>
                <div className="text-xs text-muted-foreground">{label}</div>
              </div>
            ))}
          </div>
        </div>
      </DataState>
    </div>
  )
}
