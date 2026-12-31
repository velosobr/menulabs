/** The first one comes alone. The others wait for it. */
export function loadInTurn(photos: Iterable<HTMLImageElement>): void {
  const load = (photo: HTMLImageElement) => {
    photo.srcset = photo.dataset.srcset ?? ''
    photo.addEventListener('error', () => photo.remove())
  }
  const [first, ...others] = photos
  if (!first) return
  load(first)
  for (const event of ['load', 'error']) first.addEventListener(event, () => others.forEach(load), { once: true })
}

export function removeFailedImages(images: Iterable<HTMLImageElement>): void {
  for (const image of images) {
    image.addEventListener('error', () => image.remove())
    if (image.complete) image.decode().catch(() => image.remove())
  }
}
