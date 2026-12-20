<template>
  <div class="flex h-full flex-col items-center rounded-lg bg-white p-4 text-center shadow-md transition-shadow hover:shadow-lg">
    <div class="mb-3 inline-flex h-12 w-12 items-center justify-center rounded-full bg-emerald-100">
      <img v-if="categorie.icon" :src="categorie.icon" :alt="categorie.name" class="h-6 w-6 object-contain" />
    </div>
    <h3 class="mb-1 text-base font-semibold">{{ categorie.name }}</h3>
    <p class="line-clamp-2 text-sm text-gray-600">{{ categorie.description }}</p>
  </div>
</template>

<script setup lang="ts">
import type { CategoryResponse } from '@/api/generated/types.gen';

defineProps<{ categorie: CategoryResponse }>()

</script>
