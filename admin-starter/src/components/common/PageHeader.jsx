import { useEffect } from 'react'

// Judul halaman + deskripsi + action area. Set document.title (PRD §11b).
export function PageHeader({ title, description, children }) {
  useEffect(() => {
    if (title) document.title = `${title} · Klinik Tiuwoo`
  }, [title])

  return (
    <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
      <div className="min-w-0">
        <h1 className="truncate text-2xl font-bold tracking-tight md:text-3xl">{title}</h1>
        {description && <p className="mt-1.5 text-sm text-muted-foreground">{description}</p>}
      </div>
      {children && <div className="flex shrink-0 flex-wrap items-center gap-2">{children}</div>}
    </div>
  )
}
