import { mount, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'
import PlacesList from '@/views/places/PlacesList.vue'
import { useCategoryStore } from '@/stores/useCategoryStore'
import { usePlaceStore } from '@/stores/usePlaceStore'
import type { CategoryResponse, PlaceResponse } from '@/api/generated/types.gen'

const category: CategoryResponse = {
  id: '01a28a89-2202-76fe-823e-aec4faea5d45',
  name: 'Restaurants',
  description: 'Bonnes adresses pour manger',
  icon: null,
}

const otherCategory: CategoryResponse = {
  id: '01a28a89-2202-76fe-823e-aec4faea5d46',
  name: 'Bars',
  description: 'Bars et lieux de nuit',
  icon: null,
}

const place: PlaceResponse = {
  id: '01a28a89-22d4-7d5a-b34a-a605896148f6',
  name: 'Le Petit Bistro',
  address: '1 rue de la République',
  city: 'Paris',
  country: 'France',
  website: null,
  phone: null,
  zip: '75001',
  description: 'Lieu de test',
  ratingAvg: 4.0,
  ratingCount: 1,
  category,
  createdAt: '2026-12-18T19:02:52.884878Z',
  updatedAt: '2026-12-18T19:02:52.884878Z',
}

const unratedPlace: PlaceResponse = {
  ...place,
  id: '01a28a89-22d4-7d5a-b34a-a605896148f7',
  name: 'Café Sans Note',
  ratingAvg: null,
  ratingCount: 0,
  category: otherCategory,
}

describe('PlacesList', () => {
  let pinia: ReturnType<typeof createPinia>

  beforeEach(() => {
    pinia = createPinia()
    setActivePinia(pinia)
  })

  async function mountPlaces(path = '/places') {
    const placeStore = usePlaceStore()
    const categoryStore = useCategoryStore()
    placeStore.places = [place, unratedPlace]
    categoryStore.categories = [category]
    placeStore.loading = true
    categoryStore.loading = true

    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/places', component: PlacesList }],
    })
    await router.push(path)
    await router.isReady()

    const wrapper = mount(PlacesList, {
      global: {
        plugins: [pinia, router],
        stubs: {
          PlaceCard: {
            props: ['lieu'],
            template: '<div class="place-card">{{ lieu.name }}</div>',
          },
        },
      },
    })

    await flushPromises()
    return wrapper
  }

  it('shows places without a rating by default', async () => {
    const wrapper = await mountPlaces()

    expect(wrapper.text()).toContain('Le Petit Bistro')
    expect(wrapper.text()).toContain('Café Sans Note')
    expect(wrapper.text()).not.toContain('Aucun lieu trouvé')
  })

  it('filters places using the category query parameter', async () => {
    const wrapper = await mountPlaces(`/places?category=${category.id}`)

    expect(wrapper.text()).toContain('Le Petit Bistro')
    expect(wrapper.text()).not.toContain('Café Sans Note')
  })

  it('filters places by minimum rating', async () => {
    const wrapper = await mountPlaces()
    await wrapper.find('input[type="range"]').setValue('4')

    expect(wrapper.text()).toContain('Le Petit Bistro')
    expect(wrapper.text()).not.toContain('Café Sans Note')
  })

  it('shows no place when the query category does not match', async () => {
    const wrapper = await mountPlaces('/places?category=unknown-category')

    expect(wrapper.text()).toContain('Aucun lieu trouvé')
  })
})
