import { NavLink } from 'react-router-dom'
import * as Icons from 'lucide-react'
import { navForPermissions, flatNavForPermissions } from '@/config/nav'
import { useCan } from '@/hooks/usePermissions'
import { cn } from '@/lib/utils'
import { initials } from '@/lib/format'

// Ganti dgn user dari auth store-mu nanti.
const APP_NAME = 'Admin Starter'
const APP_TAGLINE = 'Dashboard Template'
const CURRENT_USER = { name: 'Admin', role: 'admin' }

function Icon({ name, className }) {
  const C = name ? Icons[name] : null
  return C ? <C className={className} /> : null
}

const linkClass = ({ isActive }) =>
  cn(
    'group relative flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-all',
    isActive
      ? 'gradient-primary text-white shadow-lg shadow-primary/30'
      : 'text-foreground/70 hover:bg-accent hover:text-accent-foreground',
  )

const iconLinkClass = ({ isActive }) =>
  cn(
    'flex h-11 w-11 items-center justify-center rounded-xl transition-all',
    isActive
      ? 'gradient-primary text-white shadow-lg shadow-primary/30'
      : 'text-foreground/70 hover:bg-accent hover:text-accent-foreground',
  )

// Isi sidebar. `collapsed` (desktop) → mode icon-only.
export function SidebarContent({ onNavigate, collapsed = false }) {
  const can = useCan()
  const items = navForPermissions(can)
  const flat = flatNavForPermissions(can)
  const user = CURRENT_USER

  return (
    <div className="flex h-full flex-col">
      {/* Brand */}
      <div className={cn('flex h-16 items-center gap-3', collapsed ? 'justify-center px-2' : 'px-5')}>
        <div className="gradient-primary flex h-10 w-10 shrink-0 items-center justify-center rounded-xl shadow-lg shadow-primary/30">
          <Icons.LayoutGrid className="h-5 w-5 text-white" />
        </div>
        {!collapsed && (
          <div className="leading-tight">
            <div className="text-base font-bold tracking-tight">{APP_NAME}</div>
            <div className="text-[11px] text-muted-foreground">{APP_TAGLINE}</div>
          </div>
        )}
      </div>

      <nav className={cn('scrollbar-thin flex-1 overflow-y-auto py-2', collapsed ? 'flex flex-col items-center gap-1 px-2' : 'space-y-0.5 px-3')}>
        {collapsed
          ? flat.map((c) => (
              <NavLink
                key={c.to}
                to={c.to}
                onClick={onNavigate}
                className={iconLinkClass}
                end={c.end || c.to === '/dashboard'}
                title={c.label}
              >
                <Icon name={c.icon} className="h-[18px] w-[18px]" />
              </NavLink>
            ))
          : items.map((item) =>
              item.children ? (
                <div key={item.label} className="pt-4">
                  <div className="flex items-center gap-2 px-3 pb-1.5 text-[10px] font-semibold uppercase tracking-wider text-muted-foreground/70">
                    <Icon name={item.icon} className="h-3.5 w-3.5" />
                    {item.label}
                  </div>
                  {item.children.map((c) => (
                    <NavLink key={c.to} to={c.to} onClick={onNavigate} className={linkClass}>
                      <Icon name={c.icon} className="h-[18px] w-[18px] shrink-0 opacity-70" />
                      <span className="truncate">{c.label}</span>
                    </NavLink>
                  ))}
                </div>
              ) : (
                <NavLink
                  key={item.to}
                  to={item.to}
                  onClick={onNavigate}
                  className={linkClass}
                  end={item.end || item.to === '/dashboard'}
                >
                  <Icon name={item.icon} className="h-[18px] w-[18px] shrink-0" />
                  <span className="truncate">{item.label}</span>
                </NavLink>
              ),
            )}
      </nav>

      {/* User card (statis — sambungkan ke auth-mu) */}
      <div className={cn(collapsed ? 'flex justify-center p-2' : 'p-3')}>
        {collapsed ? (
          <div
            className="gradient-primary flex h-10 w-10 items-center justify-center rounded-xl text-xs font-semibold text-white"
            title={`${user.name} · ${user.role}`}
          >
            {initials(user.name)}
          </div>
        ) : (
          <div className="glass-soft flex items-center gap-3 rounded-xl px-3 py-2.5">
            <div className="gradient-primary flex h-9 w-9 shrink-0 items-center justify-center rounded-lg text-xs font-semibold text-white">
              {initials(user.name)}
            </div>
            <div className="min-w-0">
              <div className="truncate text-sm font-medium">{user.name}</div>
              <div className="truncate text-[11px] capitalize text-muted-foreground">{user.role}</div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
