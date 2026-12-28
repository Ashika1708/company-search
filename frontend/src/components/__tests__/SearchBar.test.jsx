import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import SearchBar from '../SearchBar'

describe('SearchBar', () => {
  it('submits the query and supports clearing it', () => {
    const onChange = vi.fn()
    const onSubmit = vi.fn((event) => event.preventDefault())
    render(<SearchBar value="Acme" onChange={onChange} onSubmit={onSubmit} onExample={onChange} />)
    fireEvent.click(screen.getByRole('button', { name: 'Search' }))
    expect(onSubmit).toHaveBeenCalled()
    fireEvent.click(screen.getByRole('button', { name: 'Clear search' }))
    expect(onChange).toHaveBeenCalledWith('')
  })
  it('forwards typed search input changes', () => {
    const onChange = vi.fn()
    render(<SearchBar value="" onChange={onChange} onSubmit={() => {}} onExample={() => {}} />)
    fireEvent.change(screen.getByLabelText('Search company name or company number'), { target: { value: 'Acme' } })
    expect(onChange).toHaveBeenCalledWith('Acme')
  })
  it('marks an over-limit query as invalid and explains the limit', () => {
    render(<SearchBar value={'x'.repeat(201)} onChange={() => {}} onSubmit={() => {}} onExample={() => {}} queryError="Search must be 200 characters or fewer." />)
    expect(screen.getByLabelText('Search company name or company number')).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByRole('alert')).toHaveTextContent('200 characters or fewer')
  })
  it('renders useful example searches', () => {
    render(<SearchBar value="" onChange={() => {}} onSubmit={() => {}} onExample={() => {}} />)
    expect(screen.getByRole('button', { name: 'Everline Foods' })).toBeInTheDocument()
  })
})
