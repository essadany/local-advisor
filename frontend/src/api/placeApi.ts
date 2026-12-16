// Fonctions API pour les Places

import { useAuth } from "@/composables/useAuth";
import type { Category } from "./categoryApi";

export interface Place {
  id: string;
  name: string;
  address: string;
  city: string;
  country: string | null;
  website: string | null;
  phone: string | null;
  zip: string;
  description: string;
  ratingAvg: number | null;
  ratingCount: number;
  category: Category;
  createdAt: string | null;
  updatedAt: string | null;
}

export interface CreatePlacePayload {
  name: string;
  description: string;
  address: string;
  city: string;
  zip: string;
  country: string | null;
  website: string | null;
  phone: string | null;
  categoryId: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  sort: string;
}

const { token } = useAuth();

const authHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${token.value}`
});

export const placeApi = {
  getPlaces: async (): Promise<Place[]> => {
    const response = await fetch('/api/v1/places');
    if (!response.ok) throw new Error('Erreur lors du chargement des Places');
    const data: PageResponse<Place> | Place[] = await response.json();
    return Array.isArray(data) ? data : data.content;
  },

  getPlaceById: async (id: string): Promise<Place | null> => {
    const response = await fetch(`/api/v1/places/${id}`);
    if (!response.ok) throw new Error('Erreur lors du chargement du Place');
    return await response.json();
  },

  createPlace: async (place: CreatePlacePayload): Promise<Place> => {
    const response = await fetch('/api/v1/places', {
      method: 'POST',
      headers: authHeaders(),
      body: JSON.stringify(place)
    });
    if (!response.ok) throw new Error('Erreur lors de la création du Place');
    return await response.json();
  },

  updatePlace: async (place: Place): Promise<Place> => {
    const response = await fetch(`/api/v1/places/${place.id}`, {
      method: 'PUT',
      headers: authHeaders(),
      body: JSON.stringify(place)
    });
    if (!response.ok) throw new Error('Erreur lors de la mise à jour du Place');
    return await response.json();
  },

  deletePlace: async (id: string): Promise<void> => {
    const response = await fetch(`/api/v1/places/${id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token.value}` }
    });
    if (!response.ok) throw new Error('Erreur lors de la suppression du Place');
  }
};
