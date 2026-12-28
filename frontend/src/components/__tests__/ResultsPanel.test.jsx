import { render, screen, fireEvent } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import ResultsPanel from '../ResultsPanel'

describe('ResultsPanel edge states', () => {
  it('shows the required no-results guidance and clear-filters action', () => {
    const onClearFilters = vi.fn()
    render(<ResultsPanel data={{ items: [] }} loading={false} error="" query="missing" hasFilters onClearFilters={onClearFilters} />)
    expect(screen.getByText('No companies found.')).toBeInTheDocument()
    expect(screen.getByText(/selected filters may be too restrictive/i)).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: 'Clear filters' }))
    expect(onClearFilters).toHaveBeenCalledOnce()
  })

  it('explains that the service is temporarily unavailable', () => {
    render(<ResultsPanel data={null} loading={false} error="network down" query="" hasFilters={false} />)
    expect(screen.getByText(/Company search service is temporarily unavailable/i)).toBeInTheDocument()
  })

  it('explains the documented query limit', () => {
    render(<ResultsPanel data={null} loading={false} error="Search must be 200 characters or fewer." query="" hasFilters={false} />)
    expect(screen.getByText('Search input needs attention')).toBeInTheDocument()
  })
})

describe('ResultsPanel main states', () => {
  it('shows a loading message while a request is in flight', () => {
    render(<ResultsPanel data={null} loading error="" query="Acme" hasFilters={false} />)
    expect(screen.getByText(/Searching company records/i)).toBeInTheDocument()
  })

  it('renders returned company results and invokes CSV export', () => {
    const onExport = vi.fn()
    render(<ResultsPanel data={{ items: [{ company: { id: '1', companyName: 'Acme Private Limited', companyNumber: 'U12345TN2020PTC123456', state: 'Tamil Nadu', status: 'Active', previousNames: [], incorporationDate: '2020-01-01', paidUpCapitalInr: 1000 }, matchType: 'EXACT_NAME', matchScore: 1 }], totalRecords: 1, page: 0, totalPages: 1 }} loading={false} error="" query="Acme" hasFilters={false} onExport={onExport} exporting={false} />)
    expect(screen.getByText('Acme Private Limited')).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: /export results/i }))
    expect(onExport).toHaveBeenCalledOnce()
  })
})
