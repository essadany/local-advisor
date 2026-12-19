interface ApiErrorEnvelope {
  error?: {
    message?: string
  }
}

export const toApiError = (error: unknown, fallbackMessage: string): Error => {
  if (error instanceof Error) {
    return error
  }
  if (typeof error === 'object' && error !== null) {
    const message = (error as ApiErrorEnvelope).error?.message
    if (typeof message === 'string') {
      return new Error(message)
    }
  }
  return new Error(fallbackMessage)
}
