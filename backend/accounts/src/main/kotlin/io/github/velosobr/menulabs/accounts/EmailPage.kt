package io.github.velosobr.menulabs.accounts

/** The content is HTML. Never pass a text that someone else could have written. */
internal fun emailPage(title: String, heading: String, content: List<String>, footer: String): String = listOf(
    "<!DOCTYPE html>",
    """<html lang="pt-BR">""",
    "<head>",
    """<meta charset="utf-8">""",
    """<meta name="viewport" content="width=device-width, initial-scale=1">""",
    "<title>$title</title>",
    "</head>",
    """<body style="margin:0;padding:24px 16px;background:#f6f8f5;color:#172019;font-family:Arial,Helvetica,sans-serif;font-size:16px;line-height:1.5">""",
    """<div style="max-width:480px;margin:0 auto;padding:32px 24px;background:#ffffff;border:1px solid #dce4da;border-radius:16px">""",
    """<p style="margin:0 0 24px;color:#0b7a3e;font-weight:bold">MenuLabs</p>""",
    """<h1 style="margin:0 0 12px;font-size:24px;line-height:1.25">$heading</h1>""",
    *content.toTypedArray(),
    """<p style="margin:0;padding-top:16px;border-top:1px solid #dce4da;color:#506051;font-size:14px">$footer</p>""",
    "</div>",
    "</body>",
    "</html>",
).joinToString("\n")

/** An e-mail with only text, without links. */
internal fun noticeEmail(recipient: String, subject: String, heading: String, paragraphs: List<String>, footer: String) = Email(
    recipient = recipient,
    subject = subject,
    text = (listOf(heading) + paragraphs + footer).joinToString("\n\n"),
    html = emailPage(subject, heading, paragraphs.map { """<p style="margin:0 0 24px">$it</p>""" }, footer),
)
