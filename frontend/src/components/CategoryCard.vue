<template>
  <div class="bg-white rounded-lg shadow-md overflow-hidden hover:shadow-lg transition-shadow">
    <div class="h-40 bg-emerald-50 flex items-center justify-center">
      <img
        v-if="categorie.icon"
        :src="categorie.icon"
        :alt="categorie.name"
        class="h-20 w-20 object-contain"
      />
    </div>
    <div class="p-6">
      <h2 class="text-xl font-bold text-gray-800 mb-2">{{ categorie.name }}</h2>
      <p class="text-gray-600 mb-4">{{ categorie.description ?? 'Découvrez les lieux de cette catégorie.' }}</p>
      <router-link
        :to="`/places?category=${categorie.id}`"
        class="text-emerald-600 hover:text-emerald-700 font-medium flex items-center"
      >
        Voir tous les lieux
        <ArrowRightIcon class="h-4 w-4 ml-1" />
      </router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { CategoryResponse } from '@/api/generated/types.gen';
import { ArrowRightIcon } from 'lucide-vue-next';

defineProps<{ categorie: CategoryResponse }>()
</script>
