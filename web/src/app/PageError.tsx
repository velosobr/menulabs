import { type ErrorComponentProps, useRouter } from '@tanstack/react-router'
import { errorMessage } from '@/core/api/errorMessage'

export function PageError({ error }: ErrorComponentProps) {
  const router = useRouter()
  return (
    <div role="alert">
      <title>Algo deu errado · MenuLabs</title>
      <h1 className="text-display font-bold">Não foi possível abrir esta página</h1>
      <p className="mt-2">{errorMessage(error)}</p>
      <button
        type="button"
        onClick={() => router.invalidate()}
        className="mt-4 min-h-touch cursor-pointer rounded-control bg-action-background px-4 font-semibold text-action-text active:bg-action-pressed"
      >
        Tentar de novo
      </button>
    </div>
  )
}
