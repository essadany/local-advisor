import { defineStore } from "pinia";
import { ref } from "vue";
import {
  addMyFavorite,
  deleteUser,
  getCurrentUser,
  getMyFavorites,
  getPlace,
  getUsers,
  removeMyFavorite,
  updateUser,
} from "@/api/generated/sdk.gen";
import type { PlaceResponse, UserResponse } from "@/api/generated/types.gen";
import { useAuth } from "@/composables/useAuth";

const {username} = useAuth()
export const useUserStore = defineStore('userStore', {
  state: () => ({
    user: null as UserResponse | null,
    users: ref<UserResponse[]>([]),
    favorites: ref<PlaceResponse[]>([]),
    loading: false,
    error: null as string | null,
  }),

  getters: {
    isAuthenticated: (state) => !!state.user,
    userId: (state) => state.user?.id || '',
    userName: (state) => state.user?.name || '',
    userRoles: (state) => state.user?.role || [],
    isFavorite: (state) => (placeId: string) => {
      return state.favorites.some((favorite) => favorite.id === placeId);
    }
  },

  actions: {
    async fetchUsers() {
      this.loading = true;
      this.error = null;

      try {
        const { data } = await getUsers({ throwOnError: true });
        this.users = data;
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

    async SotreConnectedUser() {
      if (this.user) return;
      if (!username) return;
      const { data } = await getCurrentUser({ throwOnError: true })
      this.user = data
    },

    async editUser(id: string, user: UserResponse) {
      try {
        const { data } = await updateUser({
          path: { id },
          body: { name: user.name, email: user.email },
          throwOnError: true,
        });
        const index = this.users.findIndex(u => u.id === id);
        if (index !== -1) this.users[index] = data;
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      }
    },

    async removeUser(id: string) {
      try {
        await deleteUser({ path: { id }, throwOnError: true });
        this.users = this.users.filter(user => user.id !== id);
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      }
    },

    async fetchFavorites() {
      this.loading = true;
      this.error = null;
      try {
        const { data } = await getMyFavorites({ throwOnError: true });
        this.favorites = data;
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      } finally {
        this.loading = false
      }
    },

    async addPlaceToFavorites(place_id: string) {
      try {
        if (!this.user?.id) {
          throw new Error("User ID is undefined");
        }
        await addMyFavorite({ body: { placeId: place_id }, throwOnError: true });
        const { data } = await getPlace({ path: { id: place_id }, throwOnError: true });
        this.favorites.push(data);
      } catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      }
    },

    async removePlaceFromFavorites(place_id: string) {
      if (!this.user) return;
      try {
        await removeMyFavorite({ path: { placeId: place_id }, throwOnError: true });
        this.favorites = this.favorites.filter(fav => fav.id !== place_id);
      }
      catch (error: unknown) {
        if (error instanceof Error) {
          this.error = error.message;
        } else {
          this.error = String(error);
        }
      }
    }
  },
});
