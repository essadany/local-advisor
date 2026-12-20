<template>
  <footer class="bg-gray-800 py-8 text-white">
    <div class="container mx-auto px-4">
      <div class="flex flex-col gap-5 md:flex-row md:items-center md:justify-between">
        <div class="flex items-center">
          <MapPin class="mr-2 h-6 w-6 text-emerald-400" />
          <span class="text-xl font-bold">GuideLocal</span>
        </div>
        <nav class="flex flex-wrap gap-x-5 gap-y-2 text-sm text-gray-300" aria-label="Navigation pied de page">
          <router-link to="/" class="transition-colors hover:text-white">Accueil</router-link>
          <router-link to="/places" class="transition-colors hover:text-white">Explorer</router-link>
          <router-link to="/categories" class="transition-colors hover:text-white">Catégories</router-link>
          <router-link to="/about" class="transition-colors hover:text-white">À propos</router-link>
          <router-link to="/contact" class="transition-colors hover:text-white">Contact</router-link>
        </nav>
      </div>
      <div
        class="mt-6 flex flex-col gap-1 border-t border-gray-700 pt-5 text-sm text-gray-400 sm:flex-row sm:justify-between"
      >
        <p>&copy; {{ currentYear }} GuideLocal</p>
        <p>Version v{{ appVersion }}</p>
      </div>
    </div>
  </footer>
</template>

<script lang="ts" setup>
import { MapPin } from 'lucide-vue-next'

const currentYear = new Date().getFullYear()
const appVersion = __APP_VERSION__
</script>
