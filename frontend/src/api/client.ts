import { client } from '@/api/generated/client.gen'
import { toApiError } from '@/api/errors'
import { useAuth } from '@/composables/useAuth'

const { token } = useAuth()

client.interceptors.error.use((error) => toApiError(error, 'Erreur inattendue'))

client.setConfig({
  baseUrl: '',
  auth: () => token.value || undefined,
})
