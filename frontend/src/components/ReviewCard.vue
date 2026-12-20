<template>
  <article
    class="flex h-full flex-col rounded-xl border border-gray-100 bg-white p-6 shadow-md transition-shadow hover:shadow-lg"
  >
    <div class="mb-4 flex items-center gap-3">
      <UserAvatar :name="review.author.name" />
      <h4 class="min-w-0 truncate font-semibold text-gray-900">
        {{ review.author.name || 'Utilisateur' }}
      </h4>
    </div>
    <div
      class="mb-3 flex items-center gap-0.5"
      role="img"
      :aria-label="`Note : ${review.rating} sur 5`"
    >
      <Star
        v-for="i in 5"
        :key="i"
        class="h-4 w-4"
        :class="i <= review.rating ? 'fill-current text-yellow-400' : 'text-gray-300'"
        aria-hidden="true"
      />
    </div>
    <p class="flex-1 text-gray-600 italic">“{{ review.content }}”</p>
    <p v-if="formattedDate" class="mt-4 text-xs text-gray-500">{{ formattedDate }}</p>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Star } from 'lucide-vue-next'
import UserAvatar from '@/components/UserAvatar.vue'
import type { ReviewResponse } from '@/api/generated/types.gen'

const props = defineProps<{ review: ReviewResponse }>()

const formattedDate = computed(() => {
  const date = new Date(props.review.createdAt)
  if (Number.isNaN(date.getTime())) return ''
  return date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric' })
})
</script>
