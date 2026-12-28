import { afterEach, describe, expect, it, vi } from 'vitest'
import { getFilters, getHealth, searchCompanies, downloadCompanies } from '../companyApi'

afterEach(() => {
  vi.restoreAllMocks()
  vi.unstubAllGlobals()
})

describe('company API integration contract', () => {
  it('requests health and filter metadata from the Java API', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce({ ok: true, json: async () => ({ status: 'UP', companyCount: 600 }) })
      .mockResolvedValueOnce({ ok: true, json: async () => ({ states: ['Tamil Nadu'], statuses: ['Active'] }) })
    vi.stubGlobal('fetch', fetchMock)

    await expect(getHealth()).resolves.toMatchObject({ status: 'UP', companyCount: 600 })
    await expect(getFilters()).resolves.toMatchObject({ states: ['Tamil Nadu'], statuses: ['Active'] })
    expect(fetchMock.mock.calls[0][0]).toContain('/api/health')
    expect(fetchMock.mock.calls[1][0]).toContain('/api/companies/filters')
  })

  it('serializes search, filters and pagination into the backend request', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, json: async () => ({ items: [], totalRecords: 0 }) })
    vi.stubGlobal('fetch', fetchMock)

    await searchCompanies({ query: 'Chandika Textiles', state: 'Tamil Nadu', status: 'Active', page: 2, size: 20 })
    const url = new URL(fetchMock.mock.calls[0][0])
    expect(url.pathname).toBe('/api/companies/search')
    expect(Object.fromEntries(url.searchParams)).toEqual({
      query: 'Chandika Textiles', state: 'Tamil Nadu', status: 'Active', page: '2', size: '20',
    })
  })

  it('passes AbortSignal through to fetch', async () => {
    const fetchMock = vi.fn().mockResolvedValue({ ok: true, json: async () => ({}) })
    vi.stubGlobal('fetch', fetchMock)
    const controller = new AbortController()
    await searchCompanies({}, controller.signal)
    expect(fetchMock.mock.calls[0][1].signal).toBe(controller.signal)
  })

  it('returns a useful message when the backend is unavailable', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('network down')))
    await expect(getHealth()).rejects.toThrow(/company search service is unavailable/i)
  })

  it('surfaces the backend validation message for non-2xx responses', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: false, status: 400, json: async () => ({ message: 'Query must not exceed 200 characters' }),
    }))
    await expect(searchCompanies({ query: 'x'.repeat(201) })).rejects.toThrow(/200 characters/)
  })

  it('requests filtered CSV export from the backend, not from frontend data', async () => {
    const blob = new Blob(['companyNumber,companyName\n'], { type: 'text/csv' })
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true, blob: async () => blob, headers: { get: () => 'attachment; filename=companies-filtered.csv' },
    })
    vi.stubGlobal('fetch', fetchMock)
    const createObjectURL = vi.fn(() => 'blob:test')
    const revokeObjectURL = vi.fn()
    Object.defineProperty(URL, 'createObjectURL', { configurable: true, value: createObjectURL })
    Object.defineProperty(URL, 'revokeObjectURL', { configurable: true, value: revokeObjectURL })
    const append = vi.spyOn(document.body, 'appendChild')
    const remove = vi.spyOn(HTMLAnchorElement.prototype, 'remove').mockImplementation(() => {})
    const click = vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => {})
    await downloadCompanies({ scope: 'filtered', query: 'Chandika', state: 'Tamil Nadu', status: 'Active' })
    const url = new URL(fetchMock.mock.calls[0][0])
    expect(url.pathname).toBe('/api/companies/export.csv')
    expect(url.searchParams.get('scope')).toBe('filtered')
    expect(url.searchParams.get('query')).toBe('Chandika')
    expect(url.searchParams.get('state')).toBe('Tamil Nadu')
    expect(url.searchParams.get('status')).toBe('Active')
    expect(append).toHaveBeenCalled()
    expect(remove).toHaveBeenCalled()
    expect(click).toHaveBeenCalled()
    expect(createObjectURL).toHaveBeenCalledWith(blob)
    expect(revokeObjectURL).toHaveBeenCalledWith('blob:test')
  })
})
