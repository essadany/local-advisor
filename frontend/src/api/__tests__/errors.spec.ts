import { describe, expect, it } from 'vitest'
import { toApiError } from '@/api/errors'

describe('toApiError', () => {
  it('uses the backend error envelope message', () => {
    const error = toApiError({ error: { message: 'Category already exists' } }, 'Fallback')

    expect(error).toBeInstanceOf(Error)
    expect(error.message).toBe('Category already exists')
  })

  it('keeps an existing Error unchanged', () => {
    const original = new TypeError('Network down')

    expect(toApiError(original, 'Fallback')).toBe(original)
  })

  it('falls back when no backend message is available', () => {
    expect(toApiError('<html>502 Bad Gateway</html>', 'Fallback').message).toBe('Fallback')
    expect(toApiError({}, 'Fallback').message).toBe('Fallback')
  })
})
