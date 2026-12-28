const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '')

async function request(path, options = {}) {
  let response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, options)
  } catch (error) {
    if (error?.name === 'AbortError') throw error
    throw new Error('The company search service is unavailable. Check that the Java backend is running and try again.')
  }
  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const body = await response.json()
      message = body.message || body.error || message
    } catch { /* use fallback message */ }
    throw new Error(message)
  }
  return response
}

export async function getHealth(signal) {
  const response = await request('/api/health', { signal })
  return response.json()
}

export async function getFilters(signal) {
  const response = await request('/api/companies/filters', { signal })
  return response.json()
}

export async function searchCompanies({ query = '', state = '', status = '', page = 0, size = 20 }, signal) {
  const params = new URLSearchParams({ query, page: String(page), size: String(size) })
  if (state) params.set('state', state)
  if (status) params.set('status', status)
  const response = await request(`/api/companies/search?${params.toString()}`, { signal })
  return response.json()
}

export async function downloadCompanies({ scope = 'all', query = '', state = '', status = '' }) {
  const params = new URLSearchParams({ scope })
  if (scope === 'filtered') {
    params.set('query', query)
    if (state) params.set('state', state)
    if (status) params.set('status', status)
  }
  const response = await request(`/api/companies/export.csv?${params.toString()}`)
  const blob = await response.blob()
  const disposition = response.headers.get('content-disposition') || ''
  const filename = disposition.match(/filename\*?=(?:UTF-8''|\")?([^\";]+)/i)?.[1] || `companies-${scope}.csv`
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = decodeURIComponent(filename)
  document.body.appendChild(anchor)
  anchor.click()
  anchor.remove()
  URL.revokeObjectURL(url)
}

export { API_BASE_URL }
