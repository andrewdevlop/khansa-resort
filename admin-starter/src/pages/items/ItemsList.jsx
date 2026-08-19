import { useState } from 'react'
import { Plus, Pencil, Trash2 } from 'lucide-react'
import { PageHeader } from '@/components/common/PageHeader'
import { DataTable } from '@/components/common/DataTable'
import { StatusBadge } from '@/components/common/StatusBadge'
import { Combobox } from '@/components/common/Combobox'
import { Button } from '@/components/ui/button'
import { useConfirm } from '@/components/common/ConfirmDialog'
import { useToast, showApiError } from '@/hooks/useToast'
import { useDebounce } from '@/hooks/useDebounce'
import { useCan } from '@/hooks/usePermissions'
import { formatRupiah } from '@/lib/format'
import { useItems, useDeleteItem } from '@/features/items/hooks'
import { ITEM_CATEGORIES } from '@/features/items/api'
import { ItemFormDialog } from './ItemFormDialog'

const CATEGORY_FILTER = [
  { value: 'all', label: 'Semua kategori' },
  ...ITEM_CATEGORIES.map((c) => ({ value: c, label: c })),
]

export default function ItemsList() {
  const toast = useToast()
  const confirm = useConfirm()
  const can = useCan()
  const [page, setPage] = useState(1)
  const [searchInput, setSearchInput] = useState('')
  const [category, setCategory] = useState('all')
  const [dialogOpen, setDialogOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const search = useDebounce(searchInput, 400)

  const { data, isLoading, isError, error } = useItems({
    page,
    pageSize: 10,
    search: search || undefined,
    category: category === 'all' ? undefined : category,
  })
  const deleteItem = useDeleteItem()

  const openCreate = () => {
    setEditing(null)
    setDialogOpen(true)
  }
  const openEdit = (row) => {
    setEditing(row)
    setDialogOpen(true)
  }

  const handleDelete = async (row) => {
    if (!(await confirm({ title: 'Hapus item?', description: `"${row.name}" akan dihapus.`, tone: 'danger' }))) return
    try {
      await deleteItem.mutateAsync(row.id)
      toast.success('Item dihapus')
    } catch (err) {
      showApiError(err)
    }
  }

  const columns = [
    { accessorKey: 'name', header: 'Nama', cell: ({ row }) => <span className="font-medium">{row.original.name}</span> },
    { accessorKey: 'category', header: 'Kategori', cell: ({ row }) => <StatusBadge status={row.original.category} tone="info" /> },
    { accessorKey: 'price', header: 'Harga', cell: ({ row }) => <span className="text-sm">{formatRupiah(row.original.price)}</span> },
    { accessorKey: 'stock', header: 'Stok', cell: ({ row }) => <span className="text-sm">{row.original.stock}</span> },
    {
      accessorKey: 'is_active',
      header: 'Status',
      cell: ({ row }) => (
        <StatusBadge status={row.original.is_active ? 'Aktif' : 'Nonaktif'} tone={row.original.is_active ? 'success' : 'muted'} />
      ),
    },
    {
      id: 'actions',
      header: '',
      cell: ({ row }) => (
        <div className="flex justify-end gap-1.5">
          {can('items.update') && (
            <Button variant="outline" size="icon" className="h-8 w-8" onClick={() => openEdit(row.original)} aria-label="Edit">
              <Pencil className="h-4 w-4" />
            </Button>
          )}
          {can('items.delete') && (
            <Button
              variant="outline"
              size="icon"
              className="h-8 w-8 text-destructive hover:border-destructive/40 hover:bg-destructive/10 hover:text-destructive"
              onClick={() => handleDelete(row.original)}
              aria-label="Hapus"
            >
              <Trash2 className="h-4 w-4" />
            </Button>
          )}
        </div>
      ),
    },
  ]

  return (
    <div>
      <PageHeader title="Items" description="Contoh modul CRUD — tiru pola ini untuk modul lain.">
        {can('items.create') && (
          <Button variant="outline" onClick={openCreate}>
            <Plus className="mr-2 h-4 w-4" /> Tambah Item
          </Button>
        )}
      </PageHeader>

      <DataTable
        columns={columns}
        data={data?.data ?? []}
        total={data?.meta?.total ?? 0}
        page={page}
        pageSize={10}
        onPageChange={setPage}
        search={searchInput}
        onSearchChange={(v) => {
          setSearchInput(v)
          setPage(1)
        }}
        isLoading={isLoading}
        isError={isError}
        error={error}
        searchPlaceholder="Cari item..."
        emptyText="Belum ada item"
        toolbar={
          <Combobox
            value={category}
            onValueChange={(v) => {
              setCategory(v)
              setPage(1)
            }}
            options={CATEGORY_FILTER}
            placeholder="Kategori"
            className="w-[170px]"
          />
        }
      />

      <ItemFormDialog open={dialogOpen} onOpenChange={setDialogOpen} item={editing} />
    </div>
  )
}
