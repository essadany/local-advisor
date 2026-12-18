// src/store/useStore.ts
import { defineStore } from 'pinia';
import { createPlace, deletePlace, getPlaces } from '@/api/generated/sdk.gen';
import type { PlaceRequest, PlaceResponse } from '@/api/generated/types.gen';
import { ref } from 'vue';

export const usePlaceStore = defineStore('place', {
  state: () => ({
    places: ref<PlaceResponse[]>([]),
    loading: false,
    error: null as string | null,
  }),

  actions: {
    async fetchPlaces() {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await getPlaces({ throwOnError: true });
        this.places = data.content;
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

    async addPlace(place: PlaceRequest): Promise<PlaceResponse | null> {
      try {
        const { data } = await createPlace({ body: place, throwOnError: true });
        this.places.push(data);
        return data;
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
        return null;
      }
    },

    async removePlace(id: string) {
      try {
        await deletePlace({ path: { id }, throwOnError: true });
        this.places = this.places.filter((place) => place.id !== id);
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      }
    },
  },
});
