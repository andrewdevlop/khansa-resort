import { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { Loader2, Hotel } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { authApi } from '@/features/admin/api'
import { showApiError } from '@/hooks/useToast'

export default function Login() {
  const navigate = useNavigate()
  const { register, handleSubmit, formState } = useForm({ defaultValues: { username: 'admin', password: '' } })

  useEffect(() => {
    document.title = 'Login · Arta Hotel IPTV'
    if (localStorage.getItem('token')) navigate('/dashboard', { replace: true })
  }, [navigate])

  const onSubmit = async (values) => {
    try {
      const { token } = await authApi.login(values)
      localStorage.setItem('token', token)
      navigate('/dashboard', { replace: true })
    } catch (err) {
      showApiError(err)
    }
  }

  return (
    <div className="space-y-6">
      <div className="space-y-1 text-center">
        <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-xl gradient-primary text-white">
          <Hotel className="h-6 w-6" />
        </div>
        <h1 className="text-xl font-semibold gradient-text">Arta Hotel IPTV</h1>
        <p className="text-sm text-muted-foreground">Admin Dashboard</p>
      </div>
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
        <div className="space-y-1.5">
          <Label htmlFor="username">Username</Label>
          <Input id="username" {...register('username')} autoComplete="username" />
        </div>
        <div className="space-y-1.5">
          <Label htmlFor="password">Password</Label>
          <Input id="password" type="password" {...register('password')} autoComplete="current-password" />
        </div>
        <Button type="submit" className="w-full" disabled={formState.isSubmitting}>
          {formState.isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
          Masuk
        </Button>
        <p className="text-center text-xs text-muted-foreground">Default: admin / admin123</p>
      </form>
    </div>
  )
}
