import { ApiError, type ApiErrorCode } from './ApiError'

const messages: Partial<Record<ApiErrorCode, string>> = {
  NETWORK: 'Sem resposta do servidor. Confira sua internet e tente de novo.',
  SERVICE_UNAVAILABLE: 'O sistema está fora do ar por um momento. Tente de novo daqui a pouco.',
  TOO_MANY_REQUESTS: 'Muitas tentativas seguidas. Espere um pouco e tente de novo.',
  UNAUTHORIZED: 'Sua sessão terminou. Entre de novo.',
  FORBIDDEN: 'Sua conta não tem permissão para isso.',
  NOT_FOUND: 'Não encontramos o que você procura.',
}

export function errorMessage(error: unknown): string {
  return (error instanceof ApiError && messages[error.code]) || 'Algo deu errado do nosso lado. Tente de novo.'
}
