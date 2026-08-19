import ReactApexChart from 'react-apexcharts'
import { useUiStore } from '@/stores/ui'

// Palet brand (teal-led). Chart pakai canvas → tidak bisa baca CSS var,
// jadi warna didefinisikan terpusat di sini (1 sumber).
export const CHART_COLORS = ['#0ea5a4', '#0891b2', '#22c55e', '#f59e0b', '#6366f1', '#ec4899']

// Deep merge sederhana (object only) untuk gabung base + override.
function merge(base, over) {
  if (!over) return base
  const out = { ...base }
  for (const k of Object.keys(over)) {
    const v = over[k]
    out[k] = v && typeof v === 'object' && !Array.isArray(v) ? merge(base[k] || {}, v) : v
  }
  return out
}

// Wrapper ApexChart bertema (clean, elegant). Props: type, series, options, height.
export function ApexChart({ type = 'area', series, options, height = 300 }) {
  const theme = useUiStore((s) => s.theme)
  const dark = theme === 'dark'
  const axisColor = dark ? '#94a3b8' : '#64748b'
  const gridColor = dark ? 'rgba(148,163,184,0.15)' : 'rgba(100,116,139,0.12)'

  const base = {
    chart: {
      fontFamily: 'Inter, ui-sans-serif, system-ui, sans-serif',
      toolbar: { show: false },
      zoom: { enabled: false },
      parentHeightOffset: 0,
      animations: { enabled: true, easing: 'easeinout', speed: 500 },
      background: 'transparent',
    },
    colors: CHART_COLORS,
    theme: { mode: dark ? 'dark' : 'light' },
    grid: {
      borderColor: gridColor,
      strokeDashArray: 4,
      padding: { left: 8, right: 8, top: 0 },
      xaxis: { lines: { show: false } },
    },
    dataLabels: { enabled: false },
    stroke: { curve: 'smooth', width: type === 'area' || type === 'line' ? 3 : 0, lineCap: 'round' },
    fill:
      type === 'area'
        ? {
            type: 'gradient',
            gradient: { shadeIntensity: 1, opacityFrom: 0.35, opacityTo: 0.02, stops: [0, 90, 100] },
          }
        : { opacity: 1 },
    xaxis: {
      labels: { style: { colors: axisColor, fontSize: '12px' } },
      axisBorder: { show: false },
      axisTicks: { show: false },
    },
    yaxis: { labels: { style: { colors: axisColor, fontSize: '12px' } } },
    legend: {
      position: 'bottom',
      horizontalAlign: 'center',
      labels: { colors: axisColor },
      markers: { radius: 12 },
      fontSize: '13px',
    },
    tooltip: { theme: dark ? 'dark' : 'light', style: { fontFamily: 'Inter' } },
    plotOptions: {
      bar: { borderRadius: 8, columnWidth: '55%', borderRadiusApplication: 'end' },
      pie: { donut: { size: '68%' } },
    },
    states: { hover: { filter: { type: 'lighten', value: 0.06 } } },
  }

  return <ReactApexChart type={type} series={series} options={merge(base, options)} height={height} />
}
