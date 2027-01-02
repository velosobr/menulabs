export function write(element: Element, text: string): void {
  if (element.textContent !== text) element.textContent = text
}

/** A copy of what is in a `<template>` of the page, with each `{name}` replaced. */
export function fromTemplate(id: string, values: Record<string, string>): HTMLElement {
  const template = document.getElementById(id) as HTMLTemplateElement
  const copy = document.importNode(template.content, true).querySelector<HTMLElement>('li, dl, .notice, .snackbar, dialog, p') as HTMLElement
  const fill = (text: string) => text.replace(/\{(\w+)\}/g, (found, name: string) => values[name] ?? found)
  for (const element of [copy, ...copy.querySelectorAll('*')]) {
    for (const { name, value } of [...element.attributes]) if (value.includes('{')) element.setAttribute(name, fill(value))
    for (const node of element.childNodes) if (node.nodeType === Node.TEXT_NODE) node.nodeValue = fill(node.nodeValue ?? '')
  }
  return copy
}
