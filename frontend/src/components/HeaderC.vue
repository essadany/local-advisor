<template>
  <header class="sticky top-0 z-40 border-b border-emerald-100/80 bg-white/95 shadow-sm backdrop-blur">
    <div class="container mx-auto px-4 py-3">
      <div class="grid grid-cols-[1fr_auto_1fr] items-center gap-4">
        <router-link
          to="/"
          class="inline-flex items-center justify-self-start rounded-md transition-opacity hover:opacity-80"
          aria-label="GuideLocal, retour à l'accueil"
        >
          <MapPin class="mr-2 h-6 w-6 text-emerald-600" />
          <span class="text-xl font-bold text-gray-900">GuideLocal</span>
        </router-link>

        <nav class="hidden items-center justify-self-center gap-1 md:flex" aria-label="Navigation principale">
          <router-link
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="rounded-full px-3 py-2 text-sm font-medium transition-colors"
            :class="
              isActive(item.to)
                ? 'bg-emerald-50 text-emerald-700 shadow-sm ring-1 ring-emerald-100'
                : 'text-gray-700 hover:bg-gray-50 hover:text-emerald-600'
            "
            :aria-current="isActive(item.to) ? 'page' : undefined"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="flex items-center justify-self-end gap-2 sm:gap-3">
          <template v-if="userStore.isAuthenticated">
            <router-link
              to="/profile"
              class="hidden items-center gap-2 rounded-full p-1 pr-2 transition-colors hover:bg-emerald-50 md:flex"
            >
              <UserAvatar :name="userStore.user?.name" size="sm" />
              <span class="max-w-32 truncate text-sm font-medium text-gray-700">
                {{ userStore.user?.name }}
              </span>
            </router-link>
            <button
              type="button"
              class="rounded-full p-2 text-gray-600 transition-colors hover:bg-emerald-50 hover:text-emerald-700"
              title="Se déconnecter"
              aria-label="Se déconnecter"
              @click="handleLogout"
            >
              <LogOut class="h-5 w-5" />
            </button>
          </template>
          <template v-else>
            <router-link
              to="/login"
              class="hidden rounded-md border border-emerald-600 px-4 py-2 text-sm font-medium text-emerald-600 transition-colors hover:bg-emerald-50 md:inline-flex"
            >
              Connexion
            </router-link>
            <router-link
              to="/register"
              class="inline-flex rounded-md bg-emerald-600 px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-emerald-700"
            >
              S'inscrire
            </router-link>
          </template>
          <button
            type="button"
            class="rounded-md p-2 text-gray-700 transition-colors hover:bg-gray-100 md:hidden"
            :aria-expanded="mobileMenuOpen"
            aria-controls="mobile-menu"
            :aria-label="mobileMenuOpen ? 'Fermer le menu' : 'Ouvrir le menu'"
            @click="toggleMobileMenu"
          >
            <Menu class="h-6 w-6" />
          </button>
        </div>
      </div>

      <div v-if="mobileMenuOpen" id="mobile-menu" class="mt-3 border-t border-gray-100 pt-3 md:hidden">
        <nav class="flex flex-col gap-1" aria-label="Navigation mobile">
          <router-link
            v-for="item in navItems"
            :key="`mobile-${item.to}`"
            :to="item.to"
            class="rounded-lg px-3 py-2 text-sm font-medium transition-colors"
            :class="
              isActive(item.to)
                ? 'bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100'
                : 'text-gray-700 hover:bg-gray-50 hover:text-emerald-600'
            "
            :aria-current="isActive(item.to) ? 'page' : undefined"
            @click="mobileMenuOpen = false"
          >
            {{ item.label }}
          </router-link>
          <template v-if="userStore.isAuthenticated">
            <router-link
              to="/profile"
              class="flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50 hover:text-emerald-600"
              @click="mobileMenuOpen = false"
            >
              <UserAvatar :name="userStore.user?.name" size="sm" />
              Mon profil
            </router-link>
            <button
              type="button"
              class="rounded-lg px-3 py-2 text-left text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50 hover:text-emerald-600"
              @click="handleLogout"
            >
              Se déconnecter
            </button>
          </template>
          <template v-else>
            <router-link
              to="/login"
              class="rounded-lg px-3 py-2 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50 hover:text-emerald-600"
              @click="mobileMenuOpen = false"
            >
              Connexion
            </router-link>
            <router-link
              to="/register"
              class="rounded-lg px-3 py-2 text-sm font-medium text-gray-700 transition-colors hover:bg-gray-50 hover:text-emerald-600"
              @click="mobileMenuOpen = false"
            >
              S'inscrire
            </router-link>
          </template>
        </nav>
      </div>
    </div>
  </header>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MapPin, Menu, LogOut } from 'lucide-vue-next'
import { useAuth } from '@/composables/useAuth'
import { useUserStore } from '@/stores/useUserStore'
import UserAvatar from '@/components/UserAvatar.vue'

const navItems = [
  { to: '/', label: 'Accueil' },
  { to: '/places', label: 'Explorer' },
  { to: '/categories', label: 'Catégories' },
  { to: '/about', label: 'À propos' },
  { to: '/contact', label: 'Contact' },
]

const route = useRoute()
const router = useRouter()
const mobileMenuOpen = ref(false)
const { logout } = useAuth()
const userStore = useUserStore()

const isActive = (to: string) =>
  to === '/' ? route.path === '/' : route.path === to || route.path.startsWith(`${to}/`)

const toggleMobileMenu = () => {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

const handleLogout = () => {
  logout()
  userStore.user = null
  mobileMenuOpen.value = false
  router.push('/')
}

watch(
  () => route.fullPath,
  () => {
    mobileMenuOpen.value = false
  },
)
</script>
