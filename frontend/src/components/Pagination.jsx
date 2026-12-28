import { ChevronLeft, ChevronRight } from 'lucide-react'

export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null
  return <nav className="pagination" aria-label="Company results pages">
    <button type="button" onClick={() => onPageChange(page - 1)} disabled={page <= 0}><ChevronLeft size={16} /> Previous</button>
    <span>Page <strong>{page + 1}</strong> of <strong>{totalPages}</strong></span>
    <button type="button" onClick={() => onPageChange(page + 1)} disabled={page + 1 >= totalPages}>Next <ChevronRight size={16} /></button>
  </nav>
}
