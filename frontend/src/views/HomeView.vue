<template>

  <!-- Section Héro -->
  <section class="bg-gradient-to-r from-emerald-500 to-teal-600 py-8 text-white md:py-10">
    <div class="container mx-auto px-4">
      <div class="grid grid-cols-1 gap-6 md:grid-cols-2">
        <div>
          <h1 class="mb-3 text-3xl font-bold md:text-4xl">
            Découvrez les meilleurs lieux près de chez vous
          </h1>
          <p class="mb-5 text-lg">Explorez, notez et partagez vos avis sur les cafés, restaurants, boutiques et
            attractions de votre ville.</p>
          <div class="bg-white rounded-lg shadow-md p-4">
            <div class="flex flex-col md:flex-row space-y-4 md:space-y-0 md:space-x-4">
              <div class="flex-grow">
                <label for="category" class="block text-gray-700 text-sm font-medium mb-1">Je recherche</label>
                <select id="category" v-model="selectedCategory"
                  class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-emerald-500 focus:border-emerald-500 text-gray-900">
                  <option value="">Sélectionner une catégorie</option>
                  <option v-for="category in categories" :key="category.id" :value="category.id">
                    {{ category.name }}
                  </option>
                </select>
              </div>
              <div class="flex-grow">
                <label for="location" class="block text-gray-700 text-sm font-medium mb-1">Localisation</label>
                <input type="text" id="location" v-model="location" placeholder="Ville ou Code Postal"
                  class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-emerald-500 focus:border-emerald-500 text-gray-900">
              </div>
              <div class="flex items-end">
                <button
                  class="w-full md:w-auto px-6 py-2 bg-emerald-600 text-white rounded-md hover:bg-emerald-700 transition">
                  Rechercher
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="flex w-full flex-col justify-center rounded-xl bg-white p-5 text-center shadow-md">
          <h2 class="mb-2 text-2xl font-bold text-gray-900">Partagez vos découvertes</h2>
          <p class="mb-5 text-sm text-gray-600">
            Vous connaissez un endroit incroyable ? Aidez les autres à le découvrir en ajoutant vos
            avis et recommandations.
          </p>
          <div class="flex flex-col justify-center gap-3 sm:flex-row">
            <router-link
              to="/places/new"
              class="rounded-md bg-emerald-600 px-6 py-3 font-bold text-white transition hover:bg-emerald-700"
            >
              Ajouter un lieu
            </router-link>
            <router-link
              to="/places"
              class="rounded-md border-2 border-emerald-600 px-6 py-3 font-bold text-emerald-700 transition hover:bg-emerald-50"
            >
              Écrire un avis
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- Section Statistiques -->
  <section class="bg-emerald-600 py-6 text-white md:py-8">
    <div class="container mx-auto px-4" v-reveal>
      <div class="grid grid-cols-2 gap-4 text-center md:grid-cols-4">
        <div>
          <h3 class="mb-1 text-3xl font-bold">{{ stats.places }}+</h3>
          <p>Lieux référencés</p>
        </div>
        <div>
          <h3 class="mb-1 text-3xl font-bold">{{ stats.users }}+</h3>
          <p>Utilisateurs actifs</p>
        </div>
        <div>
          <h3 class="mb-1 text-3xl font-bold">{{ stats.reviews }}+</h3>
          <p>Avis partagés</p>
        </div>
        <div>
          <h3 class="mb-1 text-3xl font-bold">{{ stats.cities }}+</h3>
          <p>Villes couvertes</p>
        </div>
      </div>
    </div>
  </section>

  <!-- Section Catégories -->
  <section v-if="!categoryStore.loading" class="py-6 md:py-8">
    <div class="container mx-auto px-4">
      <h2 v-reveal class="mb-6 text-center text-2xl font-bold md:text-3xl">Explorez par catégorie</h2>
      <div v-if="categories.length > 0" class="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4">
        <router-link
          v-for="(categorie, index) in categories"
          :key="categorie.id"
          :to="`/places?category=${categorie.id}`"
          class="block h-full"
          v-reveal="(index % 4) * 70"
        >
          <CategoryMiniCard :categorie="categorie" />
        </router-link>
      </div>
      <p v-else class="text-center text-gray-500">Aucune catégorie disponible pour le moment.</p>
    </div>
  </section>
  <!-- si les catégories ne sont pas encore chargées , afficher un loader-->
  <section v-else class="py-6 md:py-8">
    <div class="container mx-auto px-4 text-center">
      <p class="text-lg text-gray-600">Chargement des catégories...</p>
      <p>{{ categoryStore.error }}</p>
      <div class="loader"></div>
    </div>
  </section>

  <!-- Lieux populaires -->
  <section v-if="!placeStore.loading" class="bg-gray-100 py-6 md:py-8">
    <div class="container mx-auto px-4">
      <h2 v-reveal class="mb-3 text-center text-2xl font-bold md:text-3xl">Lieux populaires</h2>
      <p v-reveal class="mx-auto mb-6 max-w-2xl text-center text-gray-600">
        Découvrez les endroits les mieux notés et les plus appréciés par notre communauté.
      </p>

      <div v-if="popularPlaces.length > 0" class="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
        <PlaceCard
          v-for="(lieu, index) in popularPlaces"
          :key="lieu.id"
          :lieu="lieu"
          v-reveal="(index % 3) * 80"
        />
      </div>
      <p v-else class="text-center text-gray-500">Aucun lieu à afficher pour le moment.</p>

      <div class="mt-8 text-center">
        <button
          type="button"
          class="rounded-md bg-emerald-600 px-6 py-3 text-white transition hover:bg-emerald-700"
          @click="router.push('/places')"
        >
          Voir plus de lieux
        </button>
      </div>
    </div>
  </section>
  <section v-else class="py-6 md:py-8">
    <div class="container mx-auto px-4 text-center">
      <p class="text-lg text-gray-600">Chargement des lieux...</p>
      <p>{{ placeStore.error }}</p>
      <div class="loader"></div>
    </div>
  </section>

  <!-- Avis récents -->
  <section v-if="!reviewStore.loading" class="bg-white py-6 md:py-8">
    <div class="container mx-auto px-4">
      <h2 v-reveal class="mb-6 text-center text-2xl font-bold md:text-3xl">Avis récents</h2>
      <div
        v-if="recentReviews.length > 0"
        class="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3"
      >
        <ReviewCard
          v-for="(review, index) in recentReviews"
          :key="review.id"
          :review="review"
          v-reveal="(index % 3) * 80"
        />
      </div>
      <p v-else class="text-center text-gray-500">Aucun avis pour le moment.</p>
    </div>
  </section>
  <section v-else class="py-6 md:py-8">
    <div class="container mx-auto px-4 text-center">
      <p class="text-lg text-gray-600">Chargement des avis...</p>
      <p>{{ reviewStore.error }}</p>
      <div class="loader"></div>
    </div>
  </section>

</template>

<script lang="ts" setup>

import { computed, onMounted, ref } from 'vue'
import router from '@/router'
import { usePlaceStore } from '@/stores/usePlaceStore'
import { useCategoryStore } from '@/stores/useCategoryStore'
import { useReviewStore } from '@/stores/useReviewStore'
import PlaceCard from '@/components/PlaceCard.vue'
import ReviewCard from '@/components/ReviewCard.vue'
import CategoryMiniCard from '@/components/CategoryMiniCard.vue'

const selectedCategory = ref('')
const location = ref('')
const placeStore = usePlaceStore()
const reviewStore = useReviewStore()
const categoryStore = useCategoryStore()

const categories = computed(() => categoryStore.categories)
const popularPlaces = computed(() => placeStore.places.slice(0, 3))
const recentReviews = computed(() => reviewStore.reviews.slice(0, 6))
const stats = {
  places: '5,000',
  users: '250,000',
  reviews: '750,000',
  cities: '120'
}

// Initialisation
onMounted(async () => {
  if (!placeStore.loading) {
     await placeStore.fetchPlaces(); // Charger les lieux si non chargés
  }

  if (!reviewStore.loading) {
     await reviewStore.fetchReviews(); // Charger les avis si non chargés
  }
  if (!categoryStore.loading) {
     await categoryStore.fetchCategories(); // Charger les catégories si non chargées
  }
});

</script>