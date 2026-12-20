<template>

  <!-- Section Héro -->
  <section class="bg-gradient-to-r from-emerald-500 to-teal-600 text-white py-16">
    <div class="container mx-auto px-4">
      <div class="flex flex-col md:flex-row items-center">
        <div class="md:w-1/2 mb-8 md:mb-0">
          <h1 class="text-4xl md:text-5xl font-bold mb-4">Découvrez les meilleurs lieux près de chez vous</h1>
          <p class="text-xl mb-8">Explorez, notez et partagez vos avis sur les cafés, restaurants, boutiques et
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
        <div class="md:w-1/2 md:pl-12">
          <img src="../assets/logo.svg?height=400&width=500" alt="Découverte de lieux" class="rounded-lg shadow-xl">
        </div>
      </div>
    </div>
  </section>

  <!-- Section Catégories -->
  <section v-if="!categoryStore.loading" class="py-16">
    <div class="container mx-auto px-4">
      <h2 v-reveal class="mb-12 text-center text-3xl font-bold">Explorez par catégorie</h2>
      <div v-if="categories.length > 0" class="grid grid-cols-2 gap-6 md:grid-cols-3 lg:grid-cols-4">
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
  <section v-else class="py-16">
    <div class="container mx-auto px-4 text-center">
      <p class="text-lg text-gray-600">Chargement des catégories...</p>
      <p>{{ categoryStore.error }}</p>
      <div class="loader"></div>
    </div>
  </section>

  <!-- Lieux populaires -->
  <section v-if="!placeStore.loading" class="py-16 bg-gray-100">
    <div class="container mx-auto px-4">
      <h2 v-reveal class="mb-4 text-center text-3xl font-bold">Lieux populaires</h2>
      <p v-reveal class="mx-auto mb-12 max-w-2xl text-center text-gray-600">
        Découvrez les endroits les mieux notés et les plus appréciés par notre communauté.
      </p>

      <div v-if="popularPlaces.length > 0" class="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
        <PlaceCard
          v-for="(lieu, index) in popularPlaces"
          :key="lieu.id"
          :lieu="lieu"
          v-reveal="(index % 3) * 80"
        />
      </div>
      <p v-else class="text-center text-gray-500">Aucun lieu à afficher pour le moment.</p>

      <div class="mt-12 text-center">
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
  <section v-else class="py-16">
    <div class="container mx-auto px-4 text-center">
      <p class="text-lg text-gray-600">Chargement des lieux...</p>
      <p>{{ placeStore.error }}</p>
      <div class="loader"></div>
    </div>
  </section>

  <!-- Avis récents -->
  <section v-if="!reviewStore.loading" class="bg-white py-16">
    <div class="container mx-auto px-4">
      <h2 v-reveal class="mb-12 text-center text-3xl font-bold">Avis récents</h2>
      <div
        v-if="recentReviews.length > 0"
        class="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3"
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
  <section v-else class="py-16">
    <div class="container mx-auto px-4 text-center">
      <p class="text-lg text-gray-600">Chargement des avis...</p>
      <p>{{ reviewStore.error }}</p>
      <div class="loader"></div>
    </div>
  </section>

  <!-- Section Statistiques -->
  <section class="bg-emerald-600 py-12 text-white">
    <div class="container mx-auto px-4" v-reveal>
      <div class="grid grid-cols-2 gap-8 text-center md:grid-cols-4">
        <div>
          <h3 class="text-4xl font-bold mb-2">{{ stats.places }}+</h3>
          <p>Lieux référencés</p>
        </div>
        <div>
          <h3 class="text-4xl font-bold mb-2">{{ stats.users }}+</h3>
          <p>Utilisateurs actifs</p>
        </div>
        <div>
          <h3 class="text-4xl font-bold mb-2">{{ stats.reviews }}+</h3>
          <p>Avis partagés</p>
        </div>
        <div>
          <h3 class="text-4xl font-bold mb-2">{{ stats.cities }}+</h3>
          <p>Villes couvertes</p>
        </div>
      </div>
    </div>
  </section>

  <!-- Section CTA -->
  <section class="bg-white py-16">
    <div class="container mx-auto px-4 text-center" v-reveal>
      <h2 class="mb-4 text-3xl font-bold">Partagez vos découvertes</h2>
      <p class="mx-auto mb-8 max-w-2xl text-xl text-gray-600">
        Vous connaissez un endroit incroyable ? Aidez les autres à le découvrir en ajoutant vos avis et
        recommandations.
      </p>
      <div class="flex flex-col justify-center gap-4 sm:flex-row">
        <router-link
          to="/places/new"
          class="rounded-md bg-emerald-600 px-8 py-3 font-bold text-white transition hover:bg-emerald-700"
        >
          Ajouter un lieu
        </router-link>
        <router-link
          to="/places"
          class="rounded-md border-2 border-emerald-600 px-8 py-3 font-bold text-emerald-600 transition hover:bg-emerald-50"
        >
          Écrire un avis
        </router-link>
      </div>
    </div>
  </section>

</template>

<script lang="ts" setup>

import { computed, onMounted, ref } from 'vue'
import {
  Smartphone as SmartphoneIcon,
  Apple as AppleIcon
} from 'lucide-vue-next'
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
