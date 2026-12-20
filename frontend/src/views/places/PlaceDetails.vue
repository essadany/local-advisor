<template>
  <div class="min-h-screen flex flex-col bg-gray-50">
    <main class="flex-1 container mx-auto px-4 py-8">
      <div class="flex items-center text-sm text-gray-600 mb-6">
        <router-link to="/" class="hover:text-emerald-600 transition-colors">Accueil</router-link>
        <ChevronRightIcon class="h-4 w-4 mx-2" />
        <router-link to="/places" class="hover:text-emerald-600 transition-colors">Lieux</router-link>
        <ChevronRightIcon class="h-4 w-4 mx-2" />
        <span class="text-gray-800">{{ place?.name ?? 'Lieu' }}</span>
      </div>

      <div v-if="loading" class="bg-white rounded-lg shadow-md p-6 text-gray-600">Chargement...</div>
      <div v-else-if="error" class="bg-white rounded-lg shadow-md p-6 text-red-600">{{ error }}</div>

      <template v-else-if="place">
        <div class="bg-white rounded-lg shadow-md overflow-hidden mb-8">
          <div class="p-6">
            <div class="flex flex-col md:flex-row md:justify-between md:items-start mb-6">
              <div>
                <h1 class="text-3xl font-bold text-gray-800 mb-2">{{ place.name }}</h1>
                <div class="flex items-center mb-2">
                  <div class="flex">
                    <StarIcon v-for="n in 5" :key="n" class="h-5 w-5" :class="n <= Math.round(place.ratingAvg ?? 0) ? 'text-yellow-500' : 'text-gray-300'" />
                  </div>
                  <span class="ml-2 text-gray-700">{{ place.ratingAvg ?? '—' }} ({{ place.ratingCount }} avis)</span>
                </div>
                <p class="text-gray-600">{{ place.category.name }}</p>
              </div>
              <router-link :to="`/places/${place.id}/edit`" class="mt-4 md:mt-0 inline-flex items-center px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition-colors">
                <PencilIcon class="h-5 w-5 mr-2" />Modifier
              </router-link>
            </div>

            <div class="mb-6">
              <h2 class="text-xl font-bold text-gray-800 mb-3">À propos</h2>
              <p class="text-gray-700">{{ place.description }}</p>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-2">
              <div>
                <h2 class="text-xl font-bold text-gray-800 mb-3">Informations pratiques</h2>
                <ul class="space-y-3">
                  <li class="flex items-start">
                    <MapPinIcon class="h-5 w-5 text-gray-600 mr-2 mt-0.5" />
                    <div>
                      <p class="text-gray-800 font-medium">Adresse</p>
                      <p class="text-gray-600">{{ place.address }}, {{ place.zip }} {{ place.city }}<span v-if="place.country">, {{ place.country }}</span></p>
                    </div>
                  </li>
                  <li class="flex items-start" v-if="place.phone">
                    <PhoneIcon class="h-5 w-5 text-gray-600 mr-2 mt-0.5" />
                    <div>
                      <p class="text-gray-800 font-medium">Téléphone</p>
                      <p class="text-gray-600">{{ place.phone }}</p>
                    </div>
                  </li>
                  <li class="flex items-start" v-if="place.website">
                    <GlobeIcon class="h-5 w-5 text-gray-600 mr-2 mt-0.5" />
                    <div>
                      <p class="text-gray-800 font-medium">Site web</p>
                      <a :href="place.website" target="_blank" rel="noopener" class="text-emerald-600 hover:underline">{{ place.website }}</a>
                    </div>
                  </li>
                </ul>
              </div>
              <div>
                <h2 class="text-xl font-bold text-gray-800 mb-3">Localisation</h2>
                <div class="bg-gray-200 rounded-lg h-48 flex items-center justify-center">
                  <MapIcon class="h-12 w-12 text-gray-400" />
                  <span class="ml-2 text-gray-600">Carte non disponible</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-lg shadow-md overflow-hidden mb-8">
          <div class="p-6">
            <h2 class="text-2xl font-bold text-gray-800 mb-6">Avis</h2>

            <div class="border-b border-gray-200 pb-6 mb-8">
              <h3 class="text-xl font-bold text-gray-800 mb-4">Ajouter un avis</h3>
              <form @submit.prevent="submitAvis" class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700 mb-1">Note</label>
                  <div class="flex">
                    <button v-for="star in 5" :key="star" type="button" @click="newAvis.rating = star" class="focus:outline-none">
                      <StarIcon class="h-8 w-8" :class="star <= newAvis.rating ? 'text-yellow-500' : 'text-gray-300'" />
                    </button>
                  </div>
                </div>
                <div>
                  <label for="commentaire" class="block text-sm font-medium text-gray-700 mb-1">Commentaire</label>
                  <textarea id="commentaire" v-model="newAvis.content" rows="4" placeholder="Partagez votre expérience"
                    class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-transparent"></textarea>
                </div>
                <p v-if="submitError" class="text-sm text-red-600">{{ submitError }}</p>
                <button type="submit" class="px-4 py-2 bg-emerald-600 text-white rounded-md hover:bg-emerald-700 transition-colors" :disabled="submitting">
                  {{ submitting ? 'Publication...' : 'Publier mon avis' }}
                </button>
              </form>
            </div>

            <div v-if="reviewsLoading" class="text-gray-600">Chargement des avis...</div>
            <div v-else-if="reviews.length === 0" class="text-gray-600">Aucun avis pour le moment.</div>
            <div v-else class="space-y-6">
              <div
                v-for="(avis, index) in reviews"
                :key="avis.id"
                class="border-b border-gray-200 pb-6 last:border-b-0"
                v-reveal="(index % 3) * 60"
              >
                <div class="mb-2 flex items-start justify-between gap-4">
                  <div class="flex items-center gap-3">
                    <UserAvatar :name="avis.author.name ?? 'Utilisateur'" />
                    <div>
                      <h4 class="font-bold text-gray-800">{{ avis.author.name ?? 'Utilisateur' }}</h4>
                      <p v-if="avis.createdAt" class="text-sm text-gray-600">
                        {{ formatDate(avis.createdAt) }}
                      </p>
                    </div>
                  </div>
                  <div
                    class="flex shrink-0"
                    role="img"
                    :aria-label="`Note : ${avis.rating} sur 5`"
                  >
                    <StarIcon
                      v-for="n in 5"
                      :key="n"
                      class="h-4 w-4"
                      :class="n <= avis.rating ? 'text-yellow-500' : 'text-gray-300'"
                      aria-hidden="true"
                    />
                  </div>
                </div>
                <p class="text-gray-700">{{ avis.content }}</p>
              </div>
            </div>
          </div>
        </div>
      </template>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { ChevronRightIcon, GlobeIcon, MapIcon, MapPinIcon, PencilIcon, PhoneIcon, StarIcon } from 'lucide-vue-next';
import { createReview, getPlace, getReviews } from '@/api/generated/sdk.gen';
import UserAvatar from '@/components/UserAvatar.vue';
import type { PlaceResponse, ReviewResponse } from '@/api/generated/types.gen';

const route = useRoute();
const place = ref<PlaceResponse | null>(null);
const reviews = ref<ReviewResponse[]>([]);
const loading = ref(true);
const reviewsLoading = ref(true);
const submitting = ref(false);
const error = ref<string | null>(null);
const submitError = ref<string | null>(null);
const newAvis = ref({ rating: 0, content: '' });

const load = async () => {
  const id = String(route.params.id);
  loading.value = true;
  reviewsLoading.value = true;
  error.value = null;
  try {
    const { data } = await getPlace({ path: { id }, throwOnError: true });
    place.value = data;
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Erreur lors du chargement du lieu';
  } finally {
    loading.value = false;
  }
  try {
    const { data } = await getReviews({
      query: { placeId: id },
      throwOnError: true,
    });
    reviews.value = data;
  } catch {
    reviews.value = [];
  } finally {
    reviewsLoading.value = false;
  }
};

const submitAvis = async () => {
  if (!place.value) return;
  submitError.value = null;
  if (newAvis.value.rating < 1 || newAvis.value.rating > 5) {
    submitError.value = 'Veuillez attribuer une note.';
    return;
  }
  if (!newAvis.value.content.trim()) {
    submitError.value = 'Veuillez ajouter un commentaire.';
    return;
  }
  submitting.value = true;
  try {
    const { data: created } = await createReview({
      body: {
        placeId: place.value.id,
        content: newAvis.value.content.trim(),
        rating: newAvis.value.rating,
      },
      throwOnError: true,
    });
    reviews.value = [created, ...reviews.value];
    newAvis.value = { rating: 0, content: '' };
  } catch (e) {
    submitError.value = e instanceof Error ? e.message : "Erreur lors de la publication de l'avis";
  } finally {
    submitting.value = false;
  }
};

const formatDate = (dateString: string) => new Date(dateString).toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric' });

onMounted(load);
</script>
