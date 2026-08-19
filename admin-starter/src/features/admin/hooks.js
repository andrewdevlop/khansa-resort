import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { resourceApi, singletonApi, dashboardApi } from './api'

export function useResource(name, params) {
  return useQuery({ queryKey: ['res', name, params], queryFn: () => resourceApi(name).list(params) })
}
export function useCreateResource(name) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (body) => resourceApi(name).create(body),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['res', name] }),
  })
}
export function useUpdateResource(name) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, body }) => resourceApi(name).update(id, body),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['res', name] }),
  })
}
export function useDeleteResource(name) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id) => resourceApi(name).remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['res', name] }),
  })
}

export function useSingleton(name) {
  return useQuery({ queryKey: ['singleton', name], queryFn: () => singletonApi(name).get() })
}
export function useUpdateSingleton(name) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (body) => singletonApi(name).update(body),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['singleton', name] }),
  })
}

export function useDashboard() {
  return useQuery({ queryKey: ['dashboard'], queryFn: dashboardApi })
}
