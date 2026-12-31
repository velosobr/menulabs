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
    html = """
        <!DOCTYPE html>
        <html lang="pt-BR">
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Crie uma nova senha no MenuLabs</title>
        </head>
        <body style="margin:0;padding:24px 16px;background:#f6f8f5;color:#172019;font-family:Arial,Helvetica,sans-serif;font-size:16px;line-height:1.5">
        <div style="max-width:480px;margin:0 auto;padding:32px 24px;background:#ffffff;border:1px solid #dce4da;border-radius:16px">
        <p style="margin:0 0 24px;color:#0b7a3e;font-weight:bold">MenuLabs</p>
        <h1 style="margin:0 0 12px;font-size:24px;line-height:1.25">Crie uma nova senha</h1>
        <p style="margin:0 0 24px">Recebemos um pedido para trocar a senha da sua conta.</p>
        <p style="margin:0 0 24px"><a href="$link" style="display:inline-block;padding:14px 24px;background:#0b7a3e;color:#ffffff;border-radius:12px;font-weight:bold;text-decoration:none">Criar nova senha</a></p>
        <p style="margin:0 0 24px">O link vale por 1 hora e só funciona uma vez. Depois da troca, todos os aparelhos precisam entrar de novo.</p>
        <p style="margin:0 0 24px;color:#506051;font-size:14px">O botão não abre? Copie este endereço no navegador:<br><span style="word-break:break-all">$link</span></p>
        <p style="margin:0;padding-top:16px;border-top:1px solid #dce4da;color:#506051;font-size:14px">Não foi você? Ignore este e-mail. A sua senha continua a mesma.</p>
        </div>
        </body>
        </html>
    """.trimIndent(),
)
