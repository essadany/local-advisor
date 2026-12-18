import { defineStore } from 'pinia';
import { ref } from 'vue';
import { getCategories } from '@/api/generated/sdk.gen';
import type { CategoryResponse } from '@/api/generated/types.gen';

export const useCategoryStore = defineStore('category', {
  state: () => ({
    categories: ref<CategoryResponse[]>([]),
    loading: false,
    error: null as string | null,
  }),

  actions: {
    async fetchCategories() {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await getCategories({ throwOnError: true });
        this.categories = data;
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
