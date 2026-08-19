// Menu sidebar. `perm` opsional (dipakai dgn useCan untuk hide menu per akses).
export const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: 'LayoutDashboard' },
  {
    label: 'Terminal',
    icon: 'MonitorSmartphone',
    children: [
      { to: '/app-config', label: 'App Initialization', icon: 'ImageIcon' },
      { to: '/menu', label: 'Menu Utama', icon: 'LayoutGrid' },
      { to: '/banners', label: 'Banner Promo', icon: 'GalleryHorizontalEnd' },
      { to: '/ticker', label: 'Running Text', icon: 'ScrollText' },
    ],
  },
  {
    label: 'Live TV & Apps',
    icon: 'Tv',
    children: [
      { to: '/tv-channels', label: 'TV Channel', icon: 'Tv' },
      { to: '/apps', label: 'App Pihak Ketiga', icon: 'AppWindow' },
    ],
  },
  {
    label: 'Hotel Setting',
    icon: 'Building2',
    children: [
      { to: '/hotel-profile', label: 'Hotel Profile', icon: 'Building2' },
      { to: '/wifi', label: 'WiFi', icon: 'Wifi' },
      { to: '/restaurants', label: 'Restaurant', icon: 'UtensilsCrossed' },
      { to: '/facilities', label: 'Facility', icon: 'Dumbbell' },
      { to: '/nearby', label: 'Nearby Place', icon: 'MapPin' },
      { to: '/promos', label: 'Promo', icon: 'Tag' },
      { to: '/events', label: 'Event', icon: 'CalendarDays' },
      { to: '/room-types', label: 'Room Type', icon: 'BedDouble' },
    ],
  },
]

// Filter menu sesuai permission (can = fungsi dari useCan()).
export function navForPermissions(can) {
  const allow = (item) => can(item.perm)
  return NAV_ITEMS.map((item) =>
    item.children ? { ...item, children: item.children.filter(allow) } : item,
  ).filter((item) => (item.children ? item.children.length > 0 : allow(item)))
}

// Leaf links (untuk sidebar collapsed = icon-only).
export function flatNavForPermissions(can) {
  const out = []
  for (const item of navForPermissions(can)) {
    if (item.children) out.push(...item.children)
    else out.push(item)
  }
  return out
}

export function firstAllowedPath(can) {
  return flatNavForPermissions(can)[0]?.to || '/dashboard'
}
