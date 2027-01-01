package io.github.velosobr.menulabs.accounts

internal fun passwordResetEmail(recipient: String, link: String) = Email(
    recipient = recipient,
    subject = "Crie uma nova senha no MenuLabs",
    text = """
        Crie uma nova senha

        Recebemos um pedido para trocar a senha da sua conta no MenuLabs. Abra este link para criar outra:

        $link

        O link vale por 1 hora e só funciona uma vez. Depois da troca, todos os aparelhos precisam entrar de novo.

        Não foi você? Ignore este e-mail. A sua senha continua a mesma.
    """.trimIndent(),
    html = emailPage(
        title = "Crie uma nova senha no MenuLabs",
        heading = "Crie uma nova senha",
        content = listOf(
            """<p style="margin:0 0 24px">Recebemos um pedido para trocar a senha da sua conta.</p>""",
            """<p style="margin:0 0 24px"><a href="$link" style="display:inline-block;padding:14px 24px;background:#0b7a3e;color:#ffffff;border-radius:12px;font-weight:bold;text-decoration:none">Criar nova senha</a></p>""",
            """<p style="margin:0 0 24px">O link vale por 1 hora e só funciona uma vez. Depois da troca, todos os aparelhos precisam entrar de novo.</p>""",
            """<p style="margin:0 0 24px;color:#506051;font-size:14px">O botão não abre? Copie este endereço no navegador:<br><span style="word-break:break-all">$link</span></p>""",
        ),
        footer = "Não foi você? Ignore este e-mail. A sua senha continua a mesma.",
    ),
)
