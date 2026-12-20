import { RouterLinkStub, mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import FooterC from '@/components/FooterC.vue'

describe('FooterC', () => {
  it('renders the application version', () => {
    const wrapper = mount(FooterC, {
      global: { stubs: { RouterLink: RouterLinkStub } },
    })

    expect(wrapper.text()).toContain(`Version v${__APP_VERSION__}`)
  })
})
