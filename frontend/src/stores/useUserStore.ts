import { defineStore } from "pinia";
import { ref } from "vue";
import { userApi, type User } from "@/api/userApi";
import { placeApi, type Place } from "@/api/placeApi";
import { useAuth } from "@/composables/useAuth";

const {username} = useAuth()
export const useUserStore = defineStore('userStore', {
  state: () => ({
    user: null as User | null,
    users: ref<User[]>([]),
    favorites: ref<Place[]>([]),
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
        this.users = await userApi.getUsers();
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
      this.user = await userApi.getCurrentUser()
    },

    async editUser(id: string, user: User) {
      try {
        await userApi.updateUser(user);
        const index = this.users.findIndex(u => u.id === id);
        if (index !== -1) this.users[index] = { ...this.users[index], ...user };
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
        await userApi.deleteUser(id);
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
        this.favorites = await userApi.fetchFavorites();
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
        await userApi.createFavorite(place_id);
        const place = await placeApi.getPlaceById(place_id);
        if (place) {
          this.favorites.push(place);
        }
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
        await userApi.deleteFavorite(place_id);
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
