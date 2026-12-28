import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import FilterPanel from '../FilterPanel'

describe('FilterPanel', () => {
  it('exposes state and status filters and sends selections to the page', () => {
    const onStateChange = vi.fn()
    const onStatusChange = vi.fn()
    render(<FilterPanel states={['Tamil Nadu']} statuses={['Active']} state="" status="" onStateChange={onStateChange} onStatusChange={onStatusChange} onClear={() => {}} hasFilters={false} />)
    fireEvent.change(screen.getByLabelText('Filter by state'), { target: { value: 'Tamil Nadu' } })
    fireEvent.change(screen.getByLabelText('Filter by company status'), { target: { value: 'Active' } })
    expect(onStateChange).toHaveBeenCalledWith('Tamil Nadu')
    expect(onStatusChange).toHaveBeenCalledWith('Active')
  })

  it('clears selected filters and disables clear when none are active', () => {
    const onClear = vi.fn()
    const { rerender } = render(<FilterPanel states={[]} statuses={[]} state="Tamil Nadu" status="Active" onStateChange={() => {}} onStatusChange={() => {}} onClear={onClear} hasFilters />)
    fireEvent.click(screen.getByRole('button', { name: /clear filters/i }))
    expect(onClear).toHaveBeenCalledOnce()
    rerender(<FilterPanel states={[]} statuses={[]} state="" status="" onStateChange={() => {}} onStatusChange={() => {}} onClear={onClear} hasFilters={false} />)
    expect(screen.getByRole('button', { name: /clear filters/i })).toBeDisabled()
  })
})
