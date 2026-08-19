import { useState } from 'react'
import { Plus, Pencil, Trash2 } from 'lucide-react'
import { PageHeader } from '@/components/common/PageHeader'
import { DataTable } from '@/components/common/DataTable'
import { StatusBadge } from '@/components/common/StatusBadge'
import { Button } from '@/components/ui/button'
import { useConfirm } from '@/components/common/ConfirmDialog'
import { useToast, showApiError } from '@/hooks/useToast'
import { useDebounce } from '@/hooks/useDebounce'
import { RESOURCES } from '@/features/admin/registry'
import { useResource, useDeleteResource } from '@/features/admin/hooks'
import { ResourceFormDialog } from './ResourceFormDialog'

function renderCell(col, value) {
  if (value == null || value === '') return <span className="text-muted-foreground">—</span>
  switch (col.type) {
    case 'thumb':
      return <img src={value} alt="" className="h-10 w-16 rounded object-cover" />
    case 'strong':
      return <span className="font-medium">{String(value)}</span>
    case 'badge':
      return <StatusBadge status={String(value)} tone="info" />
    case 'bool':
      return <StatusBadge status={value ? 'Aktif' : 'Nonaktif'} tone={value ? 'success' : 'muted'} />
    default:
      return <span className="line-clamp-1 text-sm">{String(value)}</span>
  }
}

export default function ResourceList({ resourceKey }) {
  const cfg = RESOURCES[resourceKey]
  const toast = useToast()
  const confirm = useConfirm()
  const [page, setPage] = useState(1)
  const [searchInput, setSearchInput] = useState('')
  const [dialogOpen, setDialogOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const search = useDebounce(searchInput, 400)

  const { data, isLoading, isError, error } = useResource(cfg.apiName, {
    page, pageSize: 10, search: search || undefined,
  })
  const del = useDeleteResource(cfg.apiName)

  const handleDelete = async (row) => {
    const label = row.name || row.label || row.channel_name || row.title || row.text || 'item ini'
    if (!(await confirm({ title: `Hapus ${cfg.title}?`, description: `"${label}" akan dihapus.`, tone: 'danger' }))) return
    try {
      await del.mutateAsync(row.id)
      toast.success('Dihapus')
    } catch (err) {
      showApiError(err)
    }
  }

  const columns = [
    ...cfg.columns.map((col) => ({
      accessorKey: col.key,
      header: col.label,
      cell: ({ row }) => renderCell(col, row.original[col.key]),
    })),
    {
      id: 'actions',
      header: '',
      cell: ({ row }) => (
        <div className="flex justify-end gap-1.5">
          <Button variant="outline" size="icon" className="h-8 w-8" onClick={() => { setEditing(row.original); setDialogOpen(true) }} aria-label="Edit">
            <Pencil className="h-4 w-4" />
          </Button>
          <Button
            variant="outline" size="icon"
            className="h-8 w-8 text-destructive hover:border-destructive/40 hover:bg-destructive/10 hover:text-destructive"
            onClick={() => handleDelete(row.original)} aria-label="Hapus"
          >
            <Trash2 className="h-4 w-4" />
          </Button>
        </div>
      ),
    },
  ]

  return (
    <div>
      <PageHeader title={cfg.title} description="Kelola data yang tampil di aplikasi TV.">
        <Button variant="outline" onClick={() => { setEditing(null); setDialogOpen(true) }}>
          <Plus className="mr-2 h-4 w-4" /> Tambah
        </Button>
      </PageHeader>

      <DataTable
        columns={columns}
        data={data?.data ?? []}
        total={data?.meta?.total ?? 0}
        page={page}
        pageSize={10}
        onPageChange={setPage}
        search={searchInput}
        onSearchChange={(v) => { setSearchInput(v); setPage(1) }}
        isLoading={isLoading}
        isError={isError}
        error={error}
        searchPlaceholder={cfg.search || 'Cari…'}
        emptyText="Belum ada data"
      />

      <ResourceFormDialog open={dialogOpen} onOpenChange={setDialogOpen} cfg={cfg} row={editing} />
    </div>
  )
}
