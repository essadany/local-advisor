import { RouterLinkStub, mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import CategoryCard from '@/components/CategoryCard.vue'
import type { CategoryResponse } from '@/api/generated/types.gen'

const category: CategoryResponse = {
  id: '01a28a89-2202-76fe-823e-aec4faea5d45',
  name: 'Restaurants',
  description: 'Bonnes adresses pour manger',
  icon: 'https://api.iconify.design/lucide/utensils.svg?color=%23059669',
}

describe('CategoryCard', () => {
  it('renders the category name and description without exposing its id', () => {
    const wrapper = mount(CategoryCard, {
      props: { categorie: category },
      global: { stubs: { RouterLink: RouterLinkStub } },
    })

    expect(wrapper.text()).toContain('Restaurants')
    expect(wrapper.text()).toContain('Bonnes adresses pour manger')
    expect(wrapper.text()).not.toContain(category.id)
  })
})
