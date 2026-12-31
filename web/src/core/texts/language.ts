import { ptBR } from './pt-BR'

export type Texts = typeof ptBR

export const defaultLanguage = 'pt-BR'

export const languages: Record<string, Texts> = { [defaultLanguage]: ptBR }

export function chooseLanguage(preferred: readonly string[], available: string[]): string {
  const base = (language: string) => language.split('-')[0]
  for (const wanted of preferred) {
    const match = available.find((language) => language === wanted) ?? available.find((language) => base(language) === base(wanted))
    if (match) return match
  }
  return defaultLanguage
}
