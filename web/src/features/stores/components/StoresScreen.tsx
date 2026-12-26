import { useSuspenseQuery } from '@tanstack/react-query'
import { accountQueryOptions, type StoreMembership } from '../api/accountQueries'

const roleNames: Record<StoreMembership['role'], string | null> = {
  OWNER: 'Responsável',
  UNKNOWN: null,
}

export function StoresRoot() {
  const { data } = useSuspenseQuery(accountQueryOptions)
  return <StoresScreen stores={data.stores} />
}

function StoresScreen({ stores }: { stores: StoreMembership[] }) {
  return (
    <>
      <title>Suas lojas · MenuLabs</title>
      <h1 className="text-display font-bold">Suas lojas</h1>
      {stores.length === 0 ? (
        <p className="mt-2">Você ainda não tem uma loja.</p>
      ) : (
        <ul className="mt-4 max-w-[40rem] divide-y divide-border-divider rounded-control border border-border-divider bg-surface-raised">
          {stores.map((store) => (
            <li key={store.id} className="px-4 py-3">
              <p className="text-subtitle font-semibold">{store.name}</p>
              {roleNames[store.role] && <p className="text-text-secondary">{roleNames[store.role]}</p>}
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
