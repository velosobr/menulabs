export const access = {
  email: 'E-mail',
  password: 'Senha',
  signIn: {
    title: 'Entrar',
    text: 'Acesse a sua loja.',
    submit: 'Entrar',
    refused: { title: 'E-mail ou senha não conferem', text: 'Confira os dois e tente de novo.' },
    paused: {
      title: (minutes: number | undefined) =>
        minutes === undefined ? 'Espere um pouco para tentar' : `Espere ${minutes} ${minutes === 1 ? 'minuto' : 'minutos'} para tentar`,
      text: 'Fizemos uma pausa para proteger a sua conta.',
    },
    sessionEnded: { title: 'Entre de novo', text: 'Sua sessão terminou. Os pedidos da loja estão guardados.' },
    failed: 'Não foi possível entrar',
  },
  signOut: {
    submit: 'Sair',
    failed: 'Não foi possível sair. Confira sua internet.',
  },
  errors: {
    email: 'Use um e-mail como nome@exemplo.com.',
    emailMissing: 'Informe seu e-mail.',
    passwordMissing: 'Informe sua senha.',
  },
}
