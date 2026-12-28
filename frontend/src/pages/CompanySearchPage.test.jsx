import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { act, cleanup, fireEvent, render, screen } from '@testing-library/react'
import CompanySearchPage from './CompanySearchPage'
import { getFilters, getHealth, searchCompanies } from '../services/companyApi'

vi.mock('../services/companyApi', () => ({
  getFilters: vi.fn(),
  getHealth: vi.fn(),
  searchCompanies: vi.fn(),
  downloadCompanies: vi.fn(),
}))

vi.mock('../components/Header', () => ({ default: () => <header>Company Search</header> }))

beforeEach(() => {
  vi.useFakeTimers()
  getFilters.mockResolvedValue({ states: ['Tamil Nadu'], statuses: ['Active'] })
  getHealth.mockResolvedValue({ status: 'UP', companyCount: 600 })
  searchCompanies.mockResolvedValue({ items: [], totalRecords: 0, page: 0, size: 20, totalPages: 0 })
})

afterEach(() => {
  cleanup()
  vi.useRealTimers()
  vi.clearAllMocks()
})

describe('CompanySearchPage initial search experience', () => {
  it('does not fetch or display all companies on the first load', async () => {
    render(<CompanySearchPage />)
    expect(screen.getByRole('heading', { name: /find the right company/i })).toBeInTheDocument()
    expect(screen.getByRole('searchbox')).toBeInTheDocument()
    expect(screen.getByText(/your search starts here/i)).toBeInTheDocument()
    expect(screen.queryByRole('region', { name: /filter companies/i })).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /download all companies/i })).not.toBeInTheDocument()
    expect(searchCompanies).not.toHaveBeenCalled()
  })

  it('requests results only after a non-whitespace query is entered', async () => {
    render(<CompanySearchPage />)
    fireEvent.change(screen.getByRole('searchbox'), { target: { value: '   ' } })
    await act(async () => { vi.advanceTimersByTime(350) })
    expect(searchCompanies).not.toHaveBeenCalled()

    fireEvent.change(screen.getByRole('searchbox'), { target: { value: 'Chandika Textiles' } })
    await act(async () => { vi.advanceTimersByTime(350); await Promise.resolve() })
    expect(searchCompanies).toHaveBeenCalledWith(
      expect.objectContaining({ query: 'Chandika Textiles', page: 0, size: 20 }),
      expect.any(AbortSignal),
    )
    expect(screen.getByRole('region', { name: /filter companies/i })).toBeInTheDocument()
  })
})
