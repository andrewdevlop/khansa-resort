# Admin Starter

Boilerplate admin dashboard React siap pakai — **design system glass/gradient**, komponen lengkap, layout collapsible. Kosong dari logika bisnis biar gampang di-prompt buat bikin app baru.

## Stack
React 18 + Vite · Tailwind + shadcn/ui · TanStack Query + Table · React Router · Zustand · React Hook Form + Zod · ApexCharts · lucide-react · sonner.

## Jalanin
```bash
cp .env.example .env
npm install
npm run dev          # http://localhost:5173
```
Contoh modul **Items** pakai data **mock in-memory** → langsung jalan tanpa backend.

Scripts: `npm run dev | build | preview | lint | format | test`.

## Struktur
```
src/
├── app/            providers.jsx (Query+Toaster+Confirm+theme), routes.jsx
├── layouts/        AdminLayout.jsx (sidebar glass collapsible + topbar)
├── components/
│   ├── ui/         komponen shadcn (button, input, dialog, select, table, ...)
│   ├── common/     komposit global (lihat di bawah)
│   └── layout/     Sidebar.jsx, Topbar.jsx
├── features/<x>/   api.js + hooks.js (react-query) per modul
├── pages/<x>/      halaman (List / FormDialog / Detail)
├── stores/         ui.js (theme, sidebar collapse)
├── hooks/          useToast, useDebounce, useMediaQuery, usePermissions (stub)
├── lib/            utils (cn), http (axios), format (Rupiah/tanggal), queryClient
├── config/         env.js, nav.js (menu sidebar)
└── styles/         globals.css (design tokens + utility glass/gradient)
```

## Komponen common (siap pakai)
- **DataTable** — tabel server-side (pagination, search, toolbar, loading/empty/error). Anti-overflow.
- **PageHeader** — judul + deskripsi + slot action (set `document.title`).
- **DataState** — wrapper loading/error/empty buat non-tabel.
- **StatCard** — kartu statistik (icon gradient, hover lift).
- **StatusBadge** — badge status berwarna (auto-tone).
- **ConfirmDialog** + `useConfirm()` — konfirmasi aksi destruktif.
- **Combobox** — select **dengan search** (`{value,label}` options).
- **CurrencyInput** — input nominal format ribuan (`1.000.000`) + prefix Rp.
- **ApexChart** — wrapper chart bertema (area/bar/donut/line), light/dark aware.

## Design system
- Token warna di `src/styles/globals.css` (`:root` + `.dark`). Ganti brand cukup ubah `--primary`. Ada `--success/--warning/--info`.
- Utility: `.glass`, `.glass-soft`, `.gradient-primary`, `.gradient-text`, `.card-hover`, `.scrollbar-thin`.
- Tombol: default = gradient (CTA/submit), `variant="outline"` = pill outline (aksi/toolbar/row). Dark mode = toggle di topbar (tersimpan).
- **Jangan hardcode hex** — pakai class semantik (`bg-primary`, `text-muted-foreground`, dst).

## Nambah modul baru (tiru pola `Items`)
1. `src/features/<x>/api.js` — fungsi API (ganti mock dgn `http.get('/<x>', {params})...`). Bentuk list: `{ data, meta:{page,pageSize,total,totalPages} }`.
2. `src/features/<x>/hooks.js` — `useX`, `useCreateX`, `useUpdateX`, `useDeleteX` (invalidate `['x']`).
3. `src/pages/<x>/XList.jsx` (DataTable) + `XFormDialog.jsx` (RHF + zod + Combobox/CurrencyInput).
4. Daftarkan di `src/config/nav.js` (menu) & `src/app/routes.jsx` (route lazy).

## Catatan
- **Mock → API asli:** edit `src/features/items/api.js`, ganti isi fungsi dgn `http`. `http` (axios) sudah baca `VITE_API_BASE_URL` + sisip Bearer token dari `localStorage('token')`.
- **RBAC:** `useCan()` di `src/hooks/usePermissions.js` masih **stub (selalu true)**. Sambungkan ke auth/permission app-mu; nav & tombol aksi sudah pakai pola `can('x.action')` jadi tinggal diisi.
- **Auth:** belum ada login (sengaja). Tambahkan store auth + guard sesuai kebutuhan.
- Dockerfile + nginx.conf disertakan (build static → nginx) kalau mau deploy.
