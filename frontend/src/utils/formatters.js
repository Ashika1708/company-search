export function formatCapital(value) {
  if (value === null || value === undefined || value === '') return 'Not available'
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value))
}

export function formatDate(value) {
  if (!value) return 'Not available'
  const date = new Date(`${value}T00:00:00`)
  return Number.isNaN(date.getTime()) ? value : new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }).format(date)
}

export function matchLabel(matchType, matchedField) {
  const type = (matchType || '').toUpperCase()
  if (type.includes('IDENTIFIER')) return 'Company number match'
  if (type.includes('FORMER')) return 'Former name match'
  if (type.includes('FUZZY')) return 'Similar spelling'
  if (type.includes('PREFIX')) return 'Name starts with'
  if (type.includes('PARTIAL')) return matchedField === 'companyNumber' ? 'Partial number match' : 'Partial name match'
  if (type.includes('EXACT')) return matchedField === 'companyNumber' ? 'Exact number match' : 'Exact name match'
  if (type === 'BROWSE') return 'Company record'
  return 'Company record'
}
