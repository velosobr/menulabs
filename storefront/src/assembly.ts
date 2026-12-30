const FALL = { duration: 360, easing: 'ease-in', fill: 'backwards' } as const
const LAST_PIECE_DELAY = 120

const form = document.querySelector<HTMLFormElement>('#product')
const toppings = Array.from(document.querySelectorAll<SVGElement>('[data-option]'))
const lessMotion = window.matchMedia('(prefers-reduced-motion: reduce)')

function drawChoices({ isMoving }: { isMoving: boolean }): void {
  const chosen = Array.from(form?.querySelectorAll<HTMLInputElement>('[data-group] input:checked') ?? [], ({ value }) => value)
  for (const topping of toppings) {
    const isChosen = chosen.includes(topping.dataset.option ?? '')
    if (isChosen !== topping.hasAttribute('hidden')) continue
    topping.toggleAttribute('hidden', !isChosen)
    if (isChosen && isMoving && !lessMotion.matches) drop(topping)
  }
}

function drop(topping: SVGElement): void {
  const pieces = Array.from(topping.children)
  pieces.forEach((piece, index) => {
    piece.animate(
      [
        { transform: 'translateY(-170px)' },
        { transform: 'none', offset: 0.75, easing: 'ease-out' },
        { transform: 'translateY(-6px)', offset: 0.88, easing: 'ease-in' },
        { transform: 'none' },
      ],
      { ...FALL, delay: (index / pieces.length) * LAST_PIECE_DELAY },
    )
  })
}

form?.addEventListener('change', () => drawChoices({ isMoving: true }))
window.addEventListener('pageshow', () => drawChoices({ isMoving: false }))
drawChoices({ isMoving: false })

performance.mark('assembly-ready')
