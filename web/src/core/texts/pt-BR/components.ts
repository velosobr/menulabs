export const components = {
  sending: 'Enviando',
  showPassword: 'Mostrar a senha',
  hidePassword: 'Esconder a senha',
  increase: (what: string) => `Aumentar ${what}`,
  decrease: (what: string) => `Diminuir ${what}`,
  photo: {
    choose: 'Escolher foto',
    change: 'Trocar',
    remove: 'Remover',
    cancel: 'Cancelar',
    formats: 'JPG, PNG ou WebP',
    sending: (percent: number) => `Enviando, ${percent}%`,
  },
}
