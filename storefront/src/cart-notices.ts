import { isAvailable, nameOf, type Row } from './menu'
import { fromTemplate } from './text'

const namesOf = (rows: Row[]) => [...new Set(rows.map(nameOf))]

export function soldOutNotice(rows: Row[]): HTMLElement[] {
  const names = namesOf(rows.filter(({ canBeEdited }) => !canBeEdited))
  if (names.length === 0) return []
  return [fromTemplate(names.length === 1 ? 'one-sold-out-template' : 'many-sold-out-template', { names: names.join(', ') })]
}

export function invalidChoiceNotice(rows: Row[]): HTMLElement[] {
  const names = namesOf(rows.filter((row) => !isAvailable(row) && row.canBeEdited))
  return names.length > 0 ? [fromTemplate('invalid-choice-template', { names: names.join(', ') })] : []
}

export function lostNoteNotice(rows: Row[]): HTMLElement[] {
  const names = namesOf(rows.filter((row) => isAvailable(row) && row.line.hasNote && !row.line.item.note))
  return names.length > 0 ? [fromTemplate('lost-note-template', { names: names.join(', ') })] : []
}
