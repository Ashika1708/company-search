import { describe, expect, it } from 'vitest'
import { formatCapital, formatDate, matchLabel } from '../formatters'

describe('company display formatters', () => {
  it('formats paid-up capital in Indian currency', () => {
    expect(formatCapital(14200000)).toContain('1,42,00,000')
  })
  it('formats ISO dates without timezone shifts', () => {
    expect(formatDate('2023-07-22')).toBe('22 Jul 2023')
  })
  it('explains former-name matches', () => {
    expect(matchLabel('EXACT_FORMER_NAME', 'previousNames')).toBe('Former name match')
  })
  it('explains identifier matches without calling them CIN', () => {
    expect(matchLabel('EXACT_IDENTIFIER', 'companyNumber')).toBe('Company number match')
  })
})
