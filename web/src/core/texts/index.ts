import { chooseLanguage, languages } from './language'
import { ptBR } from './pt-BR'

export const language = chooseLanguage(navigator.languages, Object.keys(languages))

export const texts = languages[language] ?? ptBR
