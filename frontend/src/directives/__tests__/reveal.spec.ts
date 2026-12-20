import { mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { defineComponent, h, withDirectives } from 'vue'
import { vReveal } from '@/directives/reveal'

type ObserverCallback = (entries: IntersectionObserverEntry[]) => void

let observerCallback: ObserverCallback | undefined
const disconnect = vi.fn()
const observe = vi.fn()

class MockIntersectionObserver {
  constructor(callback: ObserverCallback) {
    observerCallback = callback
  }

  observe = observe
  disconnect = disconnect
  unobserve = vi.fn()
  takeRecords = () => []
  root = null
  rootMargin = ''
  thresholds = []
}

const renderWithReveal = (delay?: number) =>
  mount(
    defineComponent({
      setup() {
        return () =>
          withDirectives(h('div', { class: 'content' }, 'Contenu'), [[vReveal, delay]])
      },
    }),
  )

describe('vReveal', () => {
  beforeEach(() => {
    observerCallback = undefined
    disconnect.mockClear()
    observe.mockClear()
    vi.stubGlobal('IntersectionObserver', MockIntersectionObserver)
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('sets the reveal delay and becomes visible when intersecting', () => {
    const wrapper = renderWithReveal(120)
    const el = wrapper.element as HTMLElement

    expect(el.classList.contains('reveal')).toBe(true)
    expect(el.style.getPropertyValue('--reveal-delay')).toBe('120ms')
    expect(observe).toHaveBeenCalledWith(el)

    observerCallback?.([{ isIntersecting: true } as IntersectionObserverEntry])

    expect(el.classList.contains('is-visible')).toBe(true)
    expect(disconnect).toHaveBeenCalled()
  })

  it('disconnects the observer when the element is unmounted', () => {
    const wrapper = renderWithReveal()
    wrapper.unmount()

    expect(disconnect).toHaveBeenCalled()
  })

  it('shows the element immediately when reduced motion is enabled', () => {
    vi.stubGlobal(
      'matchMedia',
      vi.fn().mockReturnValue({ matches: true, addEventListener: vi.fn(), removeEventListener: vi.fn() }),
    )

    const wrapper = renderWithReveal()
    const el = wrapper.element as HTMLElement

    expect(el.classList.contains('reveal')).toBe(true)
    expect(el.classList.contains('is-visible')).toBe(true)
    expect(observe).not.toHaveBeenCalled()
  })

  it('shows the element immediately when IntersectionObserver is unavailable', () => {
    vi.stubGlobal('IntersectionObserver', undefined)

    const wrapper = renderWithReveal()
    const el = wrapper.element as HTMLElement

    expect(el.classList.contains('is-visible')).toBe(true)
  })
})
