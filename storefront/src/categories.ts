export function followCategories(nav: HTMLElement): void {
  const findCategories = () =>
    Array.from(nav.querySelectorAll<HTMLAnchorElement>('a[href^="#"]')).flatMap((link) => {
      const section = document.getElementById(link.getAttribute('href')?.slice(1) ?? '')
      return section ? [{ link, section }] : []
    })
  let chosen: HTMLAnchorElement | undefined
  let isUpdating = false

  const mark = (current: HTMLAnchorElement | undefined) => {
    if (!current || current.hasAttribute('aria-current')) return
    for (const link of nav.querySelectorAll('[aria-current]')) link.removeAttribute('aria-current')
    current.setAttribute('aria-current', 'true')
    nav.scrollTo({ left: current.offsetLeft - nav.clientWidth / 2 + current.offsetWidth / 2 })
  }

  const visibleCategory = () => {
    const categories = findCategories()
    const isAtTheEnd = window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 1
    if (isAtTheEnd) return categories.at(-1)?.link
    const top = nav.getBoundingClientRect().bottom + 1
    return (categories.findLast(({ section }) => section.getBoundingClientRect().top <= top) ?? categories[0])?.link
  }

  nav.addEventListener('click', ({ target }) => {
    const link = target instanceof Element ? target.closest('a') : null
    if (!link) return
    chosen = link
    mark(link)
  })

  document.addEventListener(
    'scroll',
    () => {
      if (isUpdating) return
      isUpdating = true
      requestAnimationFrame(() => {
        isUpdating = false
        if (chosen) chosen = undefined
        else mark(visibleCategory())
      })
    },
    { passive: true },
  )
}
