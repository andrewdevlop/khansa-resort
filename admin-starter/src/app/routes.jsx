import { lazy, Suspense } from 'react'
import { createBrowserRouter, Navigate } from 'react-router-dom'
import AdminLayout from '@/layouts/AdminLayout'
import AuthLayout from '@/layouts/AuthLayout'
import NotFound from '@/pages/NotFound'
import { Loader2 } from 'lucide-react'

const Dashboard = lazy(() => import('@/pages/dashboard/Dashboard'))
const ResourceList = lazy(() => import('@/pages/resource/ResourceList'))
const SingletonForm = lazy(() => import('@/pages/resource/SingletonForm'))
const Login = lazy(() => import('@/pages/auth/Login'))

function Lazy({ children }) {
  return (
    <Suspense fallback={<div className="flex h-64 items-center justify-center"><Loader2 className="h-6 w-6 animate-spin text-muted-foreground" /></div>}>
      {children}
    </Suspense>
  )
}
const r = (el) => <Lazy>{el}</Lazy>
const res = (key) => r(<ResourceList resourceKey={key} />)
const single = (key) => r(<SingletonForm singletonKey={key} />)

function RequireAuth({ children }) {
  const token = typeof localStorage !== 'undefined' ? localStorage.getItem('token') : null
  return token ? children : <Navigate to="/login" replace />
}

export const router = createBrowserRouter([
  {
    path: '/login',
    element: <AuthLayout />,
    children: [{ index: true, element: r(<Login />) }],
  },
  {
    path: '/',
    element: (
      <RequireAuth>
        <AdminLayout />
      </RequireAuth>
    ),
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },
      { path: 'dashboard', element: r(<Dashboard />) },
      // Terminal / App Initialization
      { path: 'app-config', element: single('appConfig') },
      { path: 'menu', element: res('menu') },
      { path: 'banners', element: res('banners') },
      { path: 'ticker', element: res('ticker') },
      // Live TV
      { path: 'tv-channels', element: res('tvChannels') },
      // Apps
      { path: 'apps', element: res('apps') },
      // Hotel Setting
      { path: 'hotel-profile', element: single('hotelProfile') },
      { path: 'wifi', element: single('wifi') },
      { path: 'restaurants', element: res('restaurants') },
      { path: 'facilities', element: res('facilities') },
      { path: 'nearby', element: res('nearby') },
      { path: 'promos', element: res('promos') },
      { path: 'events', element: res('events') },
      { path: 'room-types', element: res('roomTypes') },
    ],
  },
  { path: '*', element: <NotFound /> },
])
