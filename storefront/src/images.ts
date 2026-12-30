export function removeFailedImages(images: Iterable<HTMLImageElement>): void {
  for (const image of images) {
    image.addEventListener('error', () => image.remove())
    if (image.complete) image.decode().catch(() => image.remove())
  }
}
