import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'
import HeaderC from '@/components/HeaderC.vue'
import { useUserStore } from '@/stores/useUserStore'
import type { UserResponse } from '@/api/generated/types.gen'

const user: UserResponse = {
  id: 'user-1',
  name: 'Alice Dupont',
  email: 'alice@test.local',
  role: 'USER',
  createdAt: '2026-12-18T19:02:52.884878Z',
  updatedAt: '2026-12-18T19:02:52.884878Z',
}

describe('HeaderC', () => {
  let pinia: ReturnType<typeof createPinia>

  beforeEach(() => {
    localStorage.clear()
    pinia = createPinia()
    setActivePinia(pinia)
  })

  async function mountHeader(path = '/') {
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/:pathMatch(.*)*', component: { template: '<div />' } }],
    })
    await router.push(path)
    await router.isReady()

    const wrapper = mount(HeaderC, {
      global: {
        plugins: [pinia, router],
      },
    })
    return { wrapper, router }
  }

  it('marks the current page navigation link as active', async () => {
    const { wrapper } = await mountHeader('/places')
    const links = wrapper.findAll('nav[aria-label="Navigation principale"] a')
    const activeLinks = links.filter((link) => link.attributes('aria-current') === 'page')

    expect(activeLinks).toHaveLength(1)
    expect(activeLinks[0]?.text()).toBe('Explorer')
  })

  it('marks Explorer active for nested place routes', async () => {
    const { wrapper } = await mountHeader('/places/123')
    const links = wrapper.findAll('nav[aria-label="Navigation principale"] a')
    const activeLinks = links.filter((link) => link.attributes('aria-current') === 'page')

    expect(activeLinks).toHaveLength(1)
    expect(activeLinks[0]?.text()).toBe('Explorer')
  })

  it('shows login and register links for anonymous users', async () => {
    const { wrapper } = await mountHeader('/')

    expect(wrapper.text()).toContain('Connexion')
    expect(wrapper.text()).toContain("S'inscrire")
  })

  it('toggles the mobile menu with an updated accessible label', async () => {
    const { wrapper } = await mountHeader('/')
    const toggle = wrapper.find('button[aria-controls="mobile-menu"]')

    expect(toggle.attributes('aria-expanded')).toBe('false')
    expect(toggle.attributes('aria-label')).toBe('Ouvrir le menu')

    await toggle.trigger('click')

    expect(toggle.attributes('aria-expanded')).toBe('true')
    expect(toggle.attributes('aria-label')).toBe('Fermer le menu')
    expect(wrapper.find('#mobile-menu').exists()).toBe(true)
  })

  it('shows the user avatar and logs out authenticated users', async () => {
    const { wrapper, router } = await mountHeader('/places')
    const userStore = useUserStore()
    userStore.user = user
    await flushPromises()

    expect(wrapper.text()).toContain('AD')

    await wrapper.find('button[title="Se déconnecter"]').trigger('click')
    await flushPromises()

    expect(userStore.user).toBeNull()
    expect(router.currentRoute.value.path).toBe('/')
  })
})
