import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { itemsApi } from './api'

export function useItems(params) {
  return useQuery({ queryKey: ['items', 'list', params], queryFn: () => itemsApi.list(params) })
}

export function useCreateItem() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: itemsApi.create,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['items'] }),
  })
}

export function useUpdateItem() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, body }) => itemsApi.update(id, body),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['items'] }),
  })
}

export function useDeleteItem() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: itemsApi.remove,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['items'] }),
  })
}
