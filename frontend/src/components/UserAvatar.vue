<template>
  <span
    class="inline-flex shrink-0 items-center justify-center rounded-full bg-emerald-100 font-semibold text-emerald-700 ring-1 ring-emerald-200/70"
    :class="sizeClass"
    aria-hidden="true"
  >
    {{ initials }}
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { getUserInitials } from '@/utils/userInitials'

type AvatarSize = 'sm' | 'md' | 'lg'

const props = withDefaults(defineProps<{ name?: string | null; size?: AvatarSize }>(), {
  size: 'md',
})

const initials = computed(() => getUserInitials(props.name))
const sizeClass = computed(() => {
  switch (props.size) {
    case 'sm':
      return 'h-8 w-8 text-xs'
    case 'lg':
      return 'h-16 w-16 text-lg'
    default:
      return 'h-12 w-12 text-sm'
  }
})
</script>
