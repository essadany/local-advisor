import { describe, expect, it } from 'vitest'
import { getUserInitials } from '@/utils/userInitials'

describe('getUserInitials', () => {
  it('returns uppercase initial and last name initial for a full name', () => {
    expect(getUserInitials('Alice Dupont')).toBe('AD')
  })

  it('returns a single initial for a one-word name', () => {
    expect(getUserInitials('Alice')).toBe('A')
  })

  it('handles extra whitespace and multiple middle names', () => {
    expect(getUserInitials('  alice   marie   dupont ')).toBe('AD')
  })

  it('falls back to a question mark for empty names', () => {
    expect(getUserInitials('')).toBe('?')
    expect(getUserInitials(null)).toBe('?')
    expect(getUserInitials(undefined)).toBe('?')
  })
})
