import { client } from '@/api/generated/client.gen'
import { useAuth } from '@/composables/useAuth'

const { token } = useAuth()

client.setConfig({
  baseUrl: '',
  auth: () => token.value || undefined,
})
