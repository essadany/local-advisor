import { useAuth } from '@/composables/useAuth'
import type { Place } from './placeApi'

export interface User {
  id: string
  email: string
  name: string
  role: string
  createdAt: string | null
  updatedAt: string | null
}

const { token } = useAuth()

const authHeaders = () => ({
  'Content-Type': 'application/json',
  Authorization: `Bearer ${token.value}`,
})

export const userApi = {
  getCurrentUser: async (): Promise<User> => {
    const response = await fetch('/api/v1/users/me', {
      headers: { Authorization: `Bearer ${token.value}` },
    })
    if (!response.ok) throw new Error("Erreur lors du chargement de l'utilisateur")
    return await response.json()
  },

  getUserById: async (id: string): Promise<User> => {
    const response = await fetch(`/api/v1/users/${id}`, {
      headers: { Authorization: `Bearer ${token.value}` },
    })
    if (!response.ok) throw new Error("Erreur lors du chargement de l'utilisateur")
    return await response.json()
  },

  getUsers: async (): Promise<User[]> => {
    const response = await fetch('/api/v1/users', {
      headers: { Authorization: `Bearer ${token.value}` },
    })
    if (!response.ok) throw new Error('Erreur lors du chargement des utilisateurs')
    return await response.json()
  },

  updateUser: async (user: User): Promise<User> => {
    const response = await fetch(`/api/v1/users/${user.id}`, {
      method: 'PUT',
      headers: authHeaders(),
      body: JSON.stringify(user),
    })
    if (!response.ok) throw new Error("Erreur lors de la mise à jour de l'utilisateur")
    return await response.json()
  },

  deleteUser: async (id: string): Promise<void> => {
    const response = await fetch(`/api/v1/users/${id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token.value}` },
    })
    if (!response.ok) throw new Error("Erreur lors de la suppression de l'utilisateur")
  },

  fetchFavorites: async (): Promise<Place[]> => {
    const response = await fetch('/api/v1/users/me/favorites', {
      headers: { Authorization: `Bearer ${token.value}` },
    })
    if (!response.ok) throw new Error('Erreur lors du chargement des Favorites')
    return await response.json()
  },

  createFavorite: async (place_id: string): Promise<void> => {
    const response = await fetch('/api/v1/users/me/favorites', {
      method: 'POST',
      headers: authHeaders(),
      body: JSON.stringify({ placeId: place_id }),
    })
    if (!response.ok) throw new Error('Erreur lors de la création du Favorite')
  },

  deleteFavorite: async (place_id: string): Promise<void> => {
    const response = await fetch(`/api/v1/users/me/favorites/${place_id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token.value}` },
    })
    if (!response.ok) throw new Error('Erreur lors de la suppression du Favorite')
  }
}
