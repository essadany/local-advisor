import { useAuth } from "@/composables/useAuth";
export interface UserSummary {
  id: string;
  name: string;
}

export interface Review {
  id: string;
  placeId: string;
  author: UserSummary | null;
  rating: number;
  content: string;
  createdAt: string | null;
  updatedAt: string | null;
}

export interface CreateReviewPayload {
  placeId: string;
  content: string;
  rating: number;
}

const { token } = useAuth();

const authHeaders = () => ({
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${token.value}`
});

export const reviewApi = {

  getAllReviews: async (): Promise<Review[]> => {
    const response = await fetch('/api/v1/reviews');
    if (!response.ok) throw new Error('Erreur lors du chargement des Reviews');
    return await response.json();
  },

  getReviewsByPlaceId: async (place_id: string): Promise<Review[]> => {
    const response = await fetch(`/api/v1/reviews?placeId=${place_id}`, {
      headers: { Authorization: `Bearer ${token.value}` },
    });
    if (!response.ok) throw new Error('Erreur lors du chargement des Reviews');
    return await response.json();
  },

  getReviewsByUserId: async (user_id: string): Promise<Review[]> => {
    const response = await fetch(`/api/v1/reviews?userId=${user_id}`, {
      headers: { Authorization: `Bearer ${token.value}` },
    });
    if (!response.ok) throw new Error('Erreur lors du chargement des Reviews');
    return await response.json();
  },

  getReviewById: async (review_id: string): Promise<Review | null> => {
    const response = await fetch(`/api/v1/reviews/${review_id}`);
    if (!response.ok) throw new Error('Erreur lors du chargement du Review');
    return await response.json();
  },

  createReview: async (review: CreateReviewPayload): Promise<Review> => {
    const response = await fetch('/api/v1/reviews', {
      method: 'POST',
      headers: authHeaders(),
      body: JSON.stringify(review)
    });
    if (!response.ok) throw new Error('Erreur lors de la création du Review');
    return await response.json();
  },

  updateReview: async (id: string, review: CreateReviewPayload): Promise<Review> => {
    const response = await fetch(`/api/v1/reviews/${id}`, {
      method: 'PUT',
      headers: authHeaders(),
      body: JSON.stringify(review)
    });
    if (!response.ok) throw new Error('Erreur lors de la mise à jour du Review');
    return await response.json();
  },

  deleteReview: async (id: string): Promise<void> => {
    const response = await fetch(`/api/v1/reviews/${id}`, {
      method: 'DELETE',
      headers: { Authorization: `Bearer ${token.value}` },
    });
    if (!response.ok) throw new Error("Erreur lors de la suppression du Review");
  }
}
