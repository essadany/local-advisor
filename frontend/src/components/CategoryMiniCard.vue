<template>
  <div class="flex h-full flex-col items-center rounded-lg bg-white p-6 text-center shadow-md transition-shadow hover:shadow-lg">
    <div class="inline-flex items-center justify-center w-16 h-16 bg-emerald-100 rounded-full mb-4">
      <img v-if="categorie.icon" :src="categorie.icon" :alt="categorie.name" class="h-8 w-8 object-contain" />
    </div>
    <h3 class="text-lg font-semibold mb-2">{{ categorie.name }}</h3>
    <p class="text-gray-600 text-sm">{{ categorie.description }}</p>
  </div>
</template>

<script setup lang="ts">
import type { CategoryResponse } from '@/api/generated/types.gen';

defineProps<{ categorie: CategoryResponse }>()

</script>
