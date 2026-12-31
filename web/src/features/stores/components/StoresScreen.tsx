import { useSuspenseQuery } from '@tanstack/react-query'
import { texts } from '@/core/texts'
import { ScreenMessage } from '@/core/ui/feedback'
import { accountQueryOptions, type StoreMembership } from '../api/accountQueries'

const roleNames: Record<StoreMembership['role'], string | null> = {
  OWNER: texts.stores.owner,
  UNKNOWN: null,
}

export function StoresRoot() {
  const { data } = useSuspenseQuery(accountQueryOptions)
  return <StoresScreen stores={data.stores} />
}

function StoresScreen({ stores }: { stores: StoreMembership[] }) {
  if (stores.length === 0) {
    return (
      <>
        <title>{texts.common.pageTitle(texts.stores.empty.title)}</title>
        <ScreenMessage heading="h1" icon="store" title={texts.stores.empty.title}>
          {texts.stores.empty.message}
        </ScreenMessage>
      </>
    )
  }
  return (
    <>
      <title>{texts.common.pageTitle(texts.stores.title)}</title>
      <h1 className="text-display font-bold">{texts.stores.title}</h1>
      <ul className="mt-4 max-w-[40rem] divide-y divide-border-divider rounded-control border border-border-divider bg-surface-raised">
        {stores.map((store) => (
          <li key={store.id} className="px-4 py-3">
            <p className="text-subtitle font-semibold">{store.name}</p>
            {roleNames[store.role] && <p className="text-text-secondary">{roleNames[store.role]}</p>}
          </li>
        ))}
      </ul>
    </>
  )
}
