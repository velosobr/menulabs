const PREFIX = 'menulabs-key:'
const MAX_AGE_MS = 2 * 60 * 60 * 1000

interface Kept {
  key: string
  usedAt: number
}

const isKept = (value: unknown): value is Kept => typeof (value as Kept | null)?.key === 'string' && typeof (value as Kept).usedAt === 'number'

function read(store: string): unknown {
  try {
    return JSON.parse(localStorage.getItem(PREFIX + store) ?? 'null')
  } catch {
    return undefined
  }
}

/** The same key until the store has the order, also after a reload and in another tab, so that trying again never makes two. */
export function useOrderKey(store: string, now = Date.now()): string {
  const kept = read(store)
  const key = isKept(kept) && now - kept.usedAt <= MAX_AGE_MS ? kept.key : crypto.randomUUID()
  localStorage.setItem(PREFIX + store, JSON.stringify({ key, usedAt: now }))
  return key
}

export const forgetOrderKey = (store: string) => localStorage.removeItem(PREFIX + store)

/** One tab at a time. A page without HTTPS has no locks. */
export const inTurn = (store: string, send: () => Promise<void>): Promise<void> =>
  'locks' in navigator ? navigator.locks.request(PREFIX + store, send) : send()
