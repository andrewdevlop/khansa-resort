import { clsx } from 'clsx'
import { twMerge } from 'tailwind-merge'

// Helper gabungin class Tailwind (dipakai shadcn).
export function cn(...inputs) {
  return twMerge(clsx(inputs))
}
