import { defineStore } from "pinia";
import {
  createReview as createReviewRequest,
  deleteReview as deleteReviewRequest,
  getReviews,
  updateReview as updateReviewRequest,
} from "@/api/generated/sdk.gen";
import type { ReviewRequest, ReviewResponse } from "@/api/generated/types.gen";
import { ref } from "vue";

export const useReviewStore = defineStore("review", {
  state: () => ({
    reviews : ref<ReviewResponse[]>([]),
    reviewsByPlace: ref<ReviewResponse[]>([]),
    reviewsByUser: ref<ReviewResponse[]>([]),
    loading: false,
    error: null as string | null,
  }),

  actions: {
    async fetchReviews() {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await getReviews({ throwOnError: true });
        this.reviews = data;
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      } finally {
        this.loading = false;
      }
    },

    async getReviewsByPlace(place_id: string) {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await getReviews({
          query: { placeId: place_id },
          throwOnError: true,
        });
        this.reviewsByPlace = data;
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      } finally {
        this.loading = false;
      }
    },

    async getReviewsByUser(user_id: string) {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await getReviews({
          query: { userId: user_id },
          throwOnError: true,
        });
        this.reviewsByUser = data;
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
        return [];
      } finally {
        this.loading = false;
      }
    },

    async createReview(review: ReviewRequest) {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await createReviewRequest({
          body: review,
          throwOnError: true,
        });
        this.reviews.push(data);
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      } finally {
        this.loading = false;
      }
    },

    async updateReview(review: ReviewResponse) {
      this.loading = true;
      this.error = null;
      try {
        const { data: updated } = await updateReviewRequest({
          path: { id: review.id },
          body: {
            placeId: review.placeId,
            content: review.content,
            rating: review.rating,
          },
          throwOnError: true,
        });
        const index = this.reviews.findIndex((r) => r.id === review.id);
        if (index !== -1) {
          this.reviews[index] = updated;
        }
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      } finally {
        this.loading = false;
      }
    },

    async deleteReview(review_id: string) {
      this.loading = true;
      this.error = null;
      try {
        await deleteReviewRequest({ path: { id: review_id }, throwOnError: true });
        this.reviews = this.reviews.filter((review) => review.id !== review_id);
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      } finally {
        this.loading = false;
      }
    },
  },
});
