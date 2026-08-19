import { Outlet } from 'react-router-dom'
import { Sheet, SheetContent } from '@/components/ui/sheet'
import { SidebarContent } from '@/components/layout/Sidebar'
import { Topbar } from '@/components/layout/Topbar'
import { useUiStore } from '@/stores/ui'
import { cn } from '@/lib/utils'

// Shell admin: sidebar glass (desktop, collapsible) / drawer (mobile) + topbar.
export default function AdminLayout() {
  const { sidebarOpen, setSidebarOpen, sidebarCollapsed } = useUiStore()

  return (
    <div className="min-h-screen text-foreground">
      {/* Sidebar desktop (glass, collapsible) */}
      <aside
        className={cn(
          'glass fixed inset-y-0 left-0 z-40 hidden rounded-r-2xl transition-[width] duration-300 md:block',
          sidebarCollapsed ? 'w-[76px]' : 'w-64',
        )}
      >
        <SidebarContent collapsed={sidebarCollapsed} />
      </aside>

      {/* Sidebar mobile (drawer) */}
      <Sheet open={sidebarOpen} onOpenChange={setSidebarOpen}>
        <SheetContent side="left" className="w-64 border-0 bg-card/95 p-0 backdrop-blur-xl">
          <SidebarContent onNavigate={() => setSidebarOpen(false)} />
        </SheetContent>
      </Sheet>

      <div className={cn('transition-[padding] duration-300', sidebarCollapsed ? 'md:pl-[76px]' : 'md:pl-64')}>
        <Topbar onMenuClick={() => setSidebarOpen(true)} />
        <main className="mx-auto w-full max-w-screen-2xl p-4 md:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
