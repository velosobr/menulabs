import { sections } from './sections'

const productionSentinel = 'max-w-[61.5rem]'

export function Catalog() {
  const id = new URLSearchParams(window.location.search).get('section')
  const section = sections.find((candidate) => candidate.id === id)
  if (section?.fullPage) return <section.Content />
  return (
    <main id="menulabs-catalog" className={`mx-auto grid gap-6 px-4 py-5 ${productionSentinel}`}>
      {section ? (
        <>
          <a href="/" className="inline-flex min-h-touch items-center justify-self-start font-semibold text-action-background underline">Catálogo</a>
          <h1 className="text-headline font-bold">{section.title}</h1>
          <section.Content />
        </>
      ) : (
        <>
          <h1 className="text-headline font-bold">Catálogo</h1>
          <ul>
            {sections.map(({ id: target, title }) => (
              <li key={target}>
                <a href={`/?section=${target}`} className="inline-flex min-h-touch items-center font-semibold text-action-background underline">{title}</a>
              </li>
            ))}
          </ul>
        </>
      )}
    </main>
  )
}
