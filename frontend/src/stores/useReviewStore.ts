import { defineStore } from "pinia";
import { reviewApi, type Review, type CreateReviewPayload } from "@/api/reviewApi";
import { ref } from "vue";

export const useReviewStore = defineStore("review", {
  state: () => ({
    reviews : ref<Review[]>([]),
    reviewsByPlace: ref<Review[]>([]),
    reviewsByUser: ref<Review[]>([]),
    loading: false,
    error: null as string | null,
  }),

  actions: {
    async fetchReviews() {
      this.loading = true;
      this.error = null;
      try {
        this.reviews = await reviewApi.getAllReviews();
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
        this.reviewsByPlace = await reviewApi.getReviewsByPlaceId(place_id);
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
        this.reviewsByUser = await reviewApi.getReviewsByUserId(user_id);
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

    async createReview(review: CreateReviewPayload) {
      this.loading = true;
      this.error = null;
      try {
        const newReview = await reviewApi.createReview(review);
        this.reviews.push(newReview);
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

    async updateReview(review: Review) {
      this.loading = true;
      this.error = null;
      try {
        const updated = await reviewApi.updateReview(review.id, {
          placeId: review.placeId,
          content: review.content,
          rating: review.rating,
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
        await reviewApi.deleteReview(review_id);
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
