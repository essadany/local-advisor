import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import ReviewCard from '@/components/ReviewCard.vue'
import type { ReviewResponse } from '@/api/generated/types.gen'

const review: ReviewResponse = {
  id: 'review-1',
  placeId: 'place-1',
  author: { id: 'user-1', name: 'Alice Dupont' },
  content: 'Un lieu incontournable !',
  rating: 4,
  createdAt: '2026-12-18T19:02:52.884878Z',
  updatedAt: '2026-12-18T19:02:52.884878Z',
}

describe('ReviewCard', () => {
  it('renders the author initials, rating and content', () => {
    const wrapper = mount(ReviewCard, { props: { review } })

    expect(wrapper.text()).toContain('AD')
    expect(wrapper.text()).toContain('Alice Dupont')
    expect(wrapper.text()).toContain('Un lieu incontournable !')
    expect(wrapper.find('[aria-label="Note : 4 sur 5"]').exists()).toBe(true)
  })
})
