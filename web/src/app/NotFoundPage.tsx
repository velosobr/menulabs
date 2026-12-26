import { Link } from '@tanstack/react-router'

export function NotFoundPage() {
  return (
    <>
      <title>Página não encontrada · MenuLabs</title>
      <h1 className="text-display font-bold">Página não encontrada</h1>
      <p className="mt-2">Confira o endereço ou volte para o início.</p>
      <Link to="/" className="mt-4 inline-flex min-h-touch items-center font-semibold text-action-background underline">
        Ir para o início
      </Link>
    </>
  )
}
