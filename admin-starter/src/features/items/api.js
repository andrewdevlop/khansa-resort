// ⚠️ MOCK in-memory data layer (biar starter langsung jalan tanpa backend).
// Ganti isi fungsi ini dgn panggilan `http` ke API asli, mis:
//   list: (params) => http.get('/items', { params }).then((r) => r.data)
// Bentuk response list dipertahankan: { data, meta:{page,pageSize,total,totalPages} }.

export const ITEM_CATEGORIES = ['Elektronik', 'Makanan', 'Pakaian', 'Lainnya']

let DATA = [
  { id: '1', name: 'Keyboard Mekanik', category: 'Elektronik', price: 750000, stock: 24, is_active: true },
  { id: '2', name: 'Kopi Arabica 1kg', category: 'Makanan', price: 180000, stock: 60, is_active: true },
  { id: '3', name: 'Kaos Polos', category: 'Pakaian', price: 95000, stock: 120, is_active: true },
  { id: '4', name: 'Mouse Wireless', category: 'Elektronik', price: 250000, stock: 0, is_active: false },
  { id: '5', name: 'Teh Hijau', category: 'Makanan', price: 45000, stock: 200, is_active: true },
  { id: '6', name: 'Jaket Hoodie', category: 'Pakaian', price: 320000, stock: 18, is_active: true },
  { id: '7', name: 'Webcam HD', category: 'Elektronik', price: 540000, stock: 7, is_active: true },
  { id: '8', name: 'Snack Box', category: 'Lainnya', price: 65000, stock: 35, is_active: true },
]
let seq = DATA.length

const delay = (ms = 250) => new Promise((r) => setTimeout(r, ms))

export const itemsApi = {
  list: async ({ page = 1, pageSize = 10, search, category } = {}) => {
    await delay()
    let rows = [...DATA]
    if (search) rows = rows.filter((r) => r.name.toLowerCase().includes(search.toLowerCase()))
    if (category) rows = rows.filter((r) => r.category === category)
    const total = rows.length
    const start = (page - 1) * pageSize
    return {
      data: rows.slice(start, start + pageSize),
      meta: { page, pageSize, total, totalPages: Math.max(1, Math.ceil(total / pageSize)) },
    }
  },
  create: async (body) => {
    await delay(200)
    const row = { id: String(++seq), is_active: true, ...body }
    DATA = [row, ...DATA]
    return row
  },
  update: async (id, body) => {
    await delay(200)
    DATA = DATA.map((r) => (r.id === id ? { ...r, ...body } : r))
    return DATA.find((r) => r.id === id)
  },
  remove: async (id) => {
    await delay(200)
    DATA = DATA.filter((r) => r.id !== id)
    return { message: 'ok' }
  },
}
