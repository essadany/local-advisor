import { useAuth } from '@/composables/useAuth'

export interface Image {
  id: string
  url: string
  placeId: string
  userId: string
  createdAt: string | null
}

const { token } = useAuth()

export const addImage = async (imageUrl: string, place_id: string): Promise<Image> => {
  const response = await fetch('/api/v1/images', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token.value}`,
    },
    body: JSON.stringify({ imageUrl, placeId: place_id }),
  })
  if (!response.ok) throw new Error("Erreur lors de la création de l'image")
  return await response.json()
}

export const fetchImagesByPlaceId = async (place_id: string): Promise<Image[]> => {
  const response = await fetch(`/api/v1/images?placeId=${place_id}`, {
    headers: { Authorization: `Bearer ${token.value}` },
  })
  if (!response.ok) throw new Error('Erreur lors du chargement des images')
  return await response.json()
}

export const fetchImagesByUserId = async (user_id: string): Promise<Image[]> => {
  const response = await fetch(`/api/v1/images?userId=${user_id}`, {
    headers: { Authorization: `Bearer ${token.value}` },
  })
  if (!response.ok) throw new Error('Erreur lors du chargement des images')
  return await response.json()
}

export const fetchImageById = async (id: string): Promise<Image | null> => {
  const response = await fetch(`/api/v1/images/${id}`)
  if (!response.ok) throw new Error("Erreur lors du chargement de l'image")
  return await response.json()
}

export const deleteImage = async (id: string): Promise<void> => {
  const response = await fetch(`/api/v1/images/${id}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token.value}` },
  })
  if (!response.ok) throw new Error("Erreur lors de la suppression de l'image")
}
