export const access = {
  email: 'E-mail',
  password: 'Senha',
  name: 'Seu nome',
  passwordHelp: 'Pelo menos 8 caracteres.',
  paused: {
    title: (minutes: number | undefined) =>
      minutes === undefined ? 'Espere um pouco para tentar' : `Espere ${minutes} ${minutes === 1 ? 'minuto' : 'minutos'} para tentar`,
    text: 'Fizemos uma pausa para proteger a sua conta.',
  },
  signIn: {
    title: 'Entrar',
    text: 'Acesse a sua loja.',
    submit: 'Entrar',
    refused: { title: 'E-mail ou senha não conferem', text: 'Confira os dois e tente de novo.' },
    notices: {
      'session-ended': { title: 'Entre de novo', text: 'Sua sessão terminou. Os pedidos da loja estão guardados.' },
      'password-changed': { title: 'Senha trocada', text: 'Entre com a senha nova.' },
    },
    failed: 'Não foi possível entrar',
    forgot: 'Esqueci minha senha',
    noAccount: 'Ainda não tem conta?',
  },
  signUp: {
    title: 'Criar conta',
    text: 'Grátis, sem comissão e sem cartão.',
    submit: 'Criar conta',
    unavailable: { title: 'Não foi possível usar este e-mail', text: 'Se a conta já é sua, entre ou recupere a senha.' },
    failed: 'Não foi possível criar a conta',
    hasAccount: 'Já tem conta?',
  },
  recover: {
    title: 'Recuperar a senha',
    text: 'Enviamos um link para o seu e-mail.',
    submit: 'Enviar link',
    failed: 'Não foi possível enviar o link',
    back: 'Voltar para entrar',
    sent: {
      title: 'Confira o seu e-mail',
      text: (email: string) => `Se houver uma conta com ${email}, o link chega em alguns minutos.`,
    },
  },
  reset: {
    title: 'Criar nova senha',
    text: 'Os outros aparelhos vão precisar entrar de novo.',
    password: 'Nova senha',
    submit: 'Salvar senha',
    failed: 'Não foi possível salvar a senha',
    expired: { title: 'Este link não vale mais', text: 'Ele vence depois de um tempo e só funciona uma vez.', askAgain: 'Pedir outro link' },
  },
  signOut: {
    submit: 'Sair',
    failed: 'Não foi possível sair. Confira sua internet.',
  },
  errors: {
    email: 'Use um e-mail como nome@exemplo.com.',
    emailMissing: 'Informe seu e-mail.',
    nameMissing: 'Informe seu nome.',
    passwordShort: 'Use pelo menos 8 caracteres.',
    passwordLong: 'Use no máximo 128 caracteres.',
    passwordCommon: 'Essa senha é muito usada. Junte três ou quatro palavras.',
    passwordMissing: 'Informe sua senha.',
  },
}
