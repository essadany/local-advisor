// stores/useImageStore.ts
import { defineStore } from "pinia";
import { createImage, deleteImage, getImages } from "@/api/generated/sdk.gen";

export const useImageStore = defineStore("imageStore", {
  state: () => ({
    isLoading: false,
    errorMessage: null as string | null,
  }),

  getters: {
    hasError: (state) => !!state.errorMessage,
  },

  actions: {
    async addPlaceImage(imageUrl: string, place_id: string) {
      try {
        this.isLoading = true;
        this.errorMessage = null;
        const { data } = await createImage({
          body: { imageUrl, placeId: place_id },
          throwOnError: true,
        });
        return data;
      } catch (error) {
        this.errorMessage = (error as Error).message;
      } finally {
        this.isLoading = false;
      }
    },

    async getPlaceImages(place_id: string) {
      try {
        this.isLoading = true;
        this.errorMessage = null;
        const { data } = await getImages({
          query: { placeId: place_id },
          throwOnError: true,
        });
        return data;
      } catch (error) {
        this.errorMessage = (error as Error).message;
      } finally {
        this.isLoading = false;
      }
    },

    async deletePlaceImage(imageId: string) {
      try {
        this.isLoading = true;
        this.errorMessage = null;
        await deleteImage({ path: { id: imageId }, throwOnError: true });
      } catch (error) {
        this.errorMessage = (error as Error).message;
      } finally {
        this.isLoading = false;
      }
    },
  },
});
