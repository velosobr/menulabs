import generate as g
from generate import MARK, btn, callout, field, ico, opt, ph, snack, state, stepper, total

g.GROUP, g.THEME = "Painel e app: operação", ""
g.SEEN.clear()

def only(v, html): return f'<div data-only="{v}">{html}</div>'
def link(icon, text, to, cur): return f'<a href="#{to}" {"aria-current=page" if cur else ""}><span class="ind">{ico(icon)}</span>{text}</a>'
WEB = [("receipt-text", "Pedidos", "queue"), ("book-open", "Cardápio", "menu"), ("history", "Histórico", "history"), ("store", "Loja", "share")]
APP = [("receipt-text", "Pedidos", "queue"), ("ban", "Esgotados", "availability"), ("history", "Histórico", "history")]
def shell(cur, title, body, actions="", back="", bar="", extra="", app=False, status="open"):
    items = APP if app else WEB
    pill = {"open": f'<button class="shopst" data-goto="availability/tela/pausar">{ico("circle-check")}Loja aberta</button>', "paused": f'<button class="shopst off" data-goto="availability/tela/pausada">{ico("circle-pause")}Loja pausada</button>',
            "closed": f'<button class="shopst off">{ico("clock")}Loja fechada</button>'}[status]
    side = (f'<aside class="dside" data-only="desktop"><span class="lockup">{MARK}MenuLabs</span><nav aria-label="Principal">{"".join(link(i, t, p, t == cur) for i, t, p in items)}</nav><div class="shop"><b>Brasa 27</b>{pill}</div></aside>')
    lead = f'<button class="icon-btn" aria-label="Voltar" data-goto="{back}">{ico("arrow-left")}</button>' if back else f'<span class="only-phone">{MARK}</span>'
    top = f'<header class="ptop">{lead}<h1>{title}</h1>{"" if back else f"""<span class="only-phone">{pill}</span>"""}{actions}</header>'
    nav = "" if back else f'<nav class="bottom-nav" data-only="phone" aria-label="Principal">{"".join(link(i, t, p, t == cur) for i, t, p in items)}</nav>'
    foot = f'<div class="abar">{bar}</div>' if bar else ""
    return f'<div class="app panel">{side}<div class="pmain">{top}{body}{foot}{nav}</div>{extra}</div>'

# Entrar e conta
def gate(title, text, body, notice="", foot=""):
    return f'<div class="app panel gate"><div class="gbox"><span class="lockup">{MARK}MenuLabs</span><h1>{title}</h1><p class="muted">{text}</p>{notice}<div class="gform">{body}</div>{foot}</div></div>'
mail = lambda v="beatriz@brasa27.example", e="": field("E-mail", v, err=e, kind="email")
def pwd(label="Senha", v="12345678", hint="", err=""): return field(label, v, hint, err, kind="password").replace("</span></label>", f'<button class="icon-btn" type="button" aria-label="Mostrar a senha">{ico("eye")}</button></span></label>')
def login(notice="", loading=False, app=False):
    alt = '<p class="alt">Ainda não tem conta? Crie pelo navegador, em <b>menulabs.example</b>.</p>' if app else '<p class="alt">Ainda não tem conta? <a href="#access/tela/criar">Criar conta</a></p>'
    b = btn("Entrar", "block" + (" is-loading" if loading else ""), 'data-goto="queue/tela/fila"')
    forgot = "" if app else btn("Esqueci minha senha", "text", 'data-state-to="recuperar"')
    return gate("Entrar", "Acesse a sua loja.", mail() + pwd() + b + forgot, notice, alt)
def signup(errs=False, used=False):
    return gate("Criar conta", "Grátis, sem comissão e sem cartão.", field("Seu nome", "" if errs else "Beatriz Dias", err="Informe seu nome." if errs else "") + mail("beatriz@" if errs else "beatriz@brasa27.example", "Use um e-mail como nome@exemplo.com." if errs else "")
                + pwd(v="123" if errs else "12345678", hint="Pelo menos 8 caracteres.", err="Use pelo menos 8 caracteres." if errs else "") + btn("Criar conta", "block"),
                callout("warning", "Não foi possível usar este e-mail", "Se a conta já é sua, entre ou recupere a senha.", btn("Entrar", "text", 'data-state-to="entrar"')) if used else "", '<p class="alt">Já tem conta? <a href="#access/tela/entrar">Entrar</a></p>')
g.page("access", "Entrar e conta", "O lojista entra pelo celular ou pelo computador do balcão.", "Ação principal: entrar. Criar conta e recuperar a senha ficam só na web.", [
    state("entrar", "Entrar", "Abriu o painel sem sessão", login()),
    state("credenciais", "E-mail ou senha errados", "O servidor recusou", login(callout("error", "E-mail ou senha não conferem", "Confira os dois e tente de novo.")), "Não diz qual dos dois está errado, por segurança (T4)."),
    state("tentativas", "Muitas tentativas", "Errou várias vezes seguidas", login(callout("warning", "Espere 5 minutos para tentar", "Fizemos uma pausa para proteger a sua conta.")), "Aviso fixo (T4)."),
    state("entrando", "Entrando", "Tocou em Entrar", login(loading=True)),
    state("sessao", "Sessão encerrada", "Ficou muito tempo fora ou trocou a senha", login(callout("info", "Entre de novo", "Sua sessão terminou. Os pedidos da loja estão guardados.")), "Aviso fixo (T4)."),
    state("no-app", "No app", "Mesma tela, no aplicativo", login(app=True), "O app não cria conta: ele leva para a web."),
    state("criar", "Criar conta", "Primeira vez", signup()),
    state("criar-erros", "Campos com erro", "Tocou em Criar conta com erros", signup(True), "Erro em cada campo (T1)."),
    state("em-uso", "E-mail indisponível", "O e-mail não pode ser usado", signup(used=True), "Aviso fixo (T4)."),
    state("recuperar", "Recuperar a senha", "Tocou em Esqueci minha senha", gate("Recuperar a senha", "Enviamos um link para o seu e-mail.", mail() + btn("Enviar link", "block", 'data-state-to="enviado"'), foot='<p class="alt"><a href="#access/tela/entrar">Voltar para entrar</a></p>')),
    state("enviado", "Link enviado", "Pediu o link", gate("Confira o seu e-mail", "Se houver uma conta com beatriz@brasa27.example, o link chega em alguns minutos.", btn("Voltar para entrar", "secondary block", 'data-state-to="entrar"')), "A resposta é igual quando a conta não existe."),
    state("nova", "Nova senha", "Abriu o link do e-mail", gate("Criar nova senha", "Os outros aparelhos vão precisar entrar de novo.", pwd("Nova senha", hint="Pelo menos 8 caracteres.") + btn("Salvar senha", "block"))),
    state("vencido", "Link vencido", "O link já foi usado ou passou do prazo", gate("Este link não vale mais", "Ele vence depois de um tempo e só funciona uma vez.", btn("Pedir outro link", "block", 'data-state-to="recuperar"')), "Tela inteira (T5)."),
])

# Fila
O = [("148", "Recebido", "há 2 min", "Marina Souza", "Entrega, Jardim América", ["1 Duplo bacon", "1 Fritas da casa"], "R$ 64,80", "Pix a conferir", "Aceitar pedido"),
     ("147", "Recebido", "há 4 min", "Rafael Torres", "Retirada", ["2 Brasa clássico"], "R$ 57,80", "Dinheiro na retirada", "Aceitar pedido"),
     ("146", "Aceito", "há 11 min", "Dona Cida", "Entrega, Vila Nova", ["1 Combo brasa com fritas"], "R$ 47,90", "Pix confirmado", "Começar preparo"),
     ("145", "Em preparo", "há 18 min", "Bruno Alves", "Entrega, Centro", ["3 Brasa clássico"], "R$ 91,70", "Cartão na entrega", "Marcar como pronto"),
     ("144", "Pronto", "há 27 min", "Letícia Moraes", "Entrega, Centro", ["1 Duplo bacon"], "R$ 41,90", "Pix confirmado", "Saiu para entrega")]
REF = ("139", "Cancelado", "há 1 h", "Paulo Lima", "Entrega, Centro", ["1 Brasa clássico"], "R$ 33,90", "Devolver R$ 33,90", "Marcar como devolvido")
LONG = ("1.148", "Recebido", "há 1 h 40 min", "Maria Aparecida dos Santos Albuquerque de Oliveira", "Entrega, Residencial Jardim das Palmeiras Imperiais", ["50 Hambúrguer artesanal de costela com queijo coalho e geleia de pimenta", "12 Limonada", "e mais 9 itens"], "R$ 62.715,30", "Dinheiro, troco para R$ 63.000,00", "Aceitar pedido")
TO = {"Recebido": "recebido", "Aceito": "aceito", "Em preparo": "preparo", "Pronto": "pronto", "Cancelado": "devolucao"}
def tag(st): return f'<span class="tag {"need" if st in ("Recebido", "Cancelado") else ""}">{st}</span>'
def card(o, first=False, busy=False, dead=False):
    n, st, ago, who, how, items, tot, pay, act = o
    warn = pay.startswith(("Pix a", "Devolver"))
    return (f'<article class="ord {"new" if st == "Recebido" else ""}"><header><strong class="n num">{n}</strong>{tag(st)}<span class="ago">{ago}</span></header>'
            f'<a class="ocard" href="#order/tela/{TO[st]}"><div class="who"><h3>{who}</h3><b class="num">{tot}</b></div><ul>{"".join(f"<li>{i}</li>" for i in items)}</ul>'
            f'<p class="how">{ico("bike" if how.startswith("Entrega") else "shopping-bag")}{how}</p><p class="how {"warn" if warn else ""}">{ico("circle-alert" if warn else "wallet")}{pay}</p></a>'
            f'<footer>{btn(act, ("" if first else "secondary") + (" is-loading" if busy else ""), "disabled" if dead else "")}</footer></article>')
def rows(os, sel=None):
    return '<div class="rows">' + "".join(f'<a class="lrow {"sel" if o[0] == sel else ""}" href="#order/tela/{TO[o[1]]}"><strong class="num">{o[0]}</strong><span><b>{o[3]}</b><small>{o[4]}</small></span><span class="rt">{tag(o[1])}<small>{o[2]}</small></span></a>' for o in os) + "</div>"
plus = btn(ico("plus") + "<span>Novo pedido</span>", "secondary slim", 'aria-label="Novo pedido" data-goto="manual/tela/produtos"')
def chips(names): return '<nav class="fcats" aria-label="Filtro">' + "".join(f'<button class="chip" aria-pressed="{"true" if i == 0 else "false"}">{n}</button>' for i, n in enumerate(names)) + "</nav>"
def brief(o):
    n, st, ago, who, how, items, tot, pay, act = o
    paid = "ok" if "confirmado" in pay else "need"
    return (f'<div class="det"><section class="dhead"><strong class="num">{n}</strong>{tag(st)}<span class="ago">{ago}</span></section>'
            f'<section class="box"><h2>{who}</h2><p class="addr">{ico("bike" if how.startswith("Entrega") else "shopping-bag")}<span>{how}</span></p></section>'
            f'<section class="box"><h2>Itens</h2><ul class="mini-items">{"".join(f"<li><span>{i}</span></li>" for i in items)}</ul>{total([], tot)}</section>'
            f'<section class="box"><div class="ptitle"><h2>Pagamento</h2><span class="tag {paid}">{pay}</span></div></section></div>')
def queue(os=O, notice="", extra="", app=False, status="open", busy=False, dead=False, names=("Todos 5", "Novos 2", "Em andamento 2", "Prontos 1")):
    sel = os[0]
    pane = detail_body(BASE, "Recebido", number=True) if sel[0] == "148" else brief(sel)
    body = (f'<div class="split"><section class="lcol">{notice}{chips(names)}<div class="cards" data-only="phone">{"".join(card(o, i == 0, busy and i == 0, dead) for i, o in enumerate(os))}</div>{only("desktop", rows(os, sel[0]))}</section>'
            f'<section class="rcol" data-only="desktop">{pane}<div class="abar in">{btn(sel[8], "is-loading" if busy else "", "disabled" if dead else "")}{btn("Recusar" if sel[1] == "Recebido" else "Cancelar", "danger-text", "disabled" if dead else "") if sel[1] != "Cancelado" else ""}</div></section></div>')
    return shell("Pedidos", "Pedidos", body, plus, extra=extra, app=app, status=status)
def center(cur, icon, title, text, action="", acts="", status="open", kind="empty", notice="", app=False):
    return shell(cur, "Pedidos" if cur == "Pedidos" else cur, f'{f"""<div class="pad">{notice}</div>""" if notice else ""}<div class="{kind}"><span class="big">{ico(icon)}</span><h2>{title}</h2><p>{text}</p>{action}</div>', acts, status=status, app=app)

# Detalhe
BASE = dict(n="148", who="Marina Souza", phone="(16) 99123-4567", at="Hoje, 19h40", ago="há 2 min", pickup=False, pay="Pix", paid=False, note="")
def detail_body(o, st, events=None, pay_note="", notice="", refund="", number=False):
    items = ('<ul class="mini-items"><li><span><b>1 Duplo bacon</b><small>Ao ponto, queijo cheddar, molho da casa</small></span><b class="num">R$ 40,90</b></li><li><span><b>1 Fritas da casa</b></span><b class="num">R$ 18,90</b></li></ul>')
    note = f'<p class="note">{ico("message-square-text")}<span><b>Observação</b>{o["note"]}</span></p>' if o["note"] else ""
    sums = total([("Subtotal", "R$ 59,80"), ("Retirada", "Grátis")] if o["pickup"] else [("Subtotal", "R$ 59,80"), ("Entrega", "R$ 5,00")], "R$ 59,80" if o["pickup"] else "R$ 64,80")
    dest = (f'<p class="addr">{ico("shopping-bag")}<span>Retirada na loja</span></p>' if o["pickup"] else
            f'<p class="addr">{ico("map-pin")}<span>Rua das Acácias, 120, Apto 32<br>Jardim América</span></p>')
    paid = '<span class="tag ok">Confirmado</span>' if o["paid"] else f'<span class="tag need">{refund or "A receber"}</span>'
    ev = events or [("19h40", "Pedido recebido pelo site")]
    log = '<section class="box"><h2>Registro</h2><ol class="log">' + "".join(f'<li><time class="num">{t}</time><span>{x}</span></li>' for t, x in ev) + "</ol></section>"
    return (f'<div class="det">{notice}<section class="dhead">{f"""<strong class="num">{o["n"]}</strong>""" if number else ""}{tag(st)}<span class="ago">{o["at"]}</span></section>'
            f'<section class="box"><h2>{o["who"]}</h2><p class="addr">{ico("phone")}<span>{o["phone"]}</span></p>{dest}<div class="brow">{btn(ico("message-circle") + "WhatsApp", "outline")}{"" if o["pickup"] else btn(ico("map") + "Mapa", "outline")}</div></section>'
            f'<section class="box"><h2>Itens</h2>{items}{note}{sums}</section>'
            f'<section class="box"><div class="ptitle"><h2>{o["pay"]}</h2>{paid}</div>{f"<p>{pay_note}</p>" if pay_note else ""}</section>{log}</div>')
def order(st, bar, extra="", **k):
    o = {**BASE, **{x: k.pop(x) for x in list(k) if x in BASE}}
    return shell("Pedidos", f'Pedido {o["n"]}', detail_body(o, st, **k), back="queue/tela/fila", bar=bar, extra=extra)
def sheet(title, text, reasons, sel, go, other=False, extra=""):
    t = '<div class="field"><label>Conte o motivo<textarea rows="2" maxlength="200">Acabou o gás da cozinha</textarea></label><div class="help">Só a sua loja vê este texto.<span class="count">23/200</span></div></div>' if other else ""
    return (f'<div class="overlay sheet-overlay" data-overlay data-static><div class="sheet" role="dialog" aria-label="{title}"><h2>{title}</h2><p>{text}</p>{extra}<div class="opts">{"".join(opt(r, "", "radio", r == sel, gid="r") for r in reasons)}</div>{t}'
            f'<div class="sacts">{btn(go, "danger block")}{btn("Voltar", "text block")}</div></div></div>')
EV = [("19h40", "Pedido recebido pelo site"), ("19h42", "Aceito por Beatriz"), ("19h43", "Pix confirmado por Beatriz"), ("19h44", "Preparo iniciado por João"), ("20h02", "Pronto, por João"), ("20h05", "Saiu para entrega, por Beatriz")]
CHECK = "Confira R$ 64,80 no extrato do seu banco, não no comprovante enviado pelo cliente."

g.page("queue", "Fila de pedidos", "A tela que fica aberta o dia todo. A pergunta é: o que eu faço agora?", "Ação principal: aceitar o próximo pedido. A cor forte marca só o que pede ação.", [
    state("fila", "Com pedidos", "Há pedidos em aberto", queue()),
    state("chegou", "Pedido novo chegou", "O aviso toca até alguém abrir o pedido", queue(notice=f'<button class="ring" data-goto="order/tela/recebido">{ico("bell-ring")}<span><b>Pedido novo: 148</b>Toque para ver e parar o som</span></button>')),
    state("aceitando", "Aceitando", "Tocou em Aceitar", queue(busy=True)),
    state("falhou", "Não conseguiu aceitar", "O servidor não respondeu", queue(extra=snack("O pedido 148 não foi aceito", "Tentar de novo")), "Aviso rápido (T3). O pedido continua como Recebido."),
    state("som", "Som desligado pelo navegador", "Abriu o painel e ainda não tocou na tela", queue(notice=callout("warning", "O som está desligado", "O navegador só toca depois de um toque seu. Deixe esta aba aberta.", btn("Ligar o som", "text"))), "Aviso fixo (T4), só na web."),
    state("offline", "Sem conexão", "A internet caiu", queue(notice=callout("error", "Sem conexão desde 19h52", "Pedidos novos não vão aparecer. Estamos tentando reconectar."), dead=True), "Aviso fixo (T4). As ações ficam desligadas."),
    state("devolucao", "Devolução pendente", "Pedido pago e depois cancelado", queue([O[0], REF, O[2]], names=("Todos 3", "Novos 1", "Em andamento 1", "Devolver 1")), "Fica na fila até a loja marcar a devolução."),
    state("pausada", "Loja pausada", "A loja pausou os pedidos", queue(O[2:], callout("warning", "A loja está pausada", "Você não recebe pedidos novos até retomar.", btn("Retomar pedidos", "text")), status="paused", names=("Todos 3", "Em andamento 2", "Prontos 1")), "Aviso fixo (T4)."),
    state("vazia", "Sem pedidos", "Nenhum pedido em aberto", center("Pedidos", "receipt-text", "Tudo em dia", "Os pedidos novos aparecem aqui, com aviso sonoro.", btn("Compartilhar o link da loja", "secondary"), plus)),
    state("fechada", "Loja fechada", "Fora do horário, sem pedidos", center("Pedidos", "moon", "A loja está fechada", "Abre amanhã às 18h. Se quiser, lance um pedido da conversa.", btn("Novo pedido", "secondary", 'data-goto="manual/tela/produtos"'), status="closed")),
    state("carregando", "Carregando", "Primeira abertura", shell("Pedidos", "Pedidos", '<div class="pad stack" aria-busy="true">' + '<div class="skel"><div class="skeleton line" style="width:40%"></div><div class="skeleton line" style="width:75%"></div><div class="skeleton line" style="width:60%"></div><div class="skeleton" style="height:52px"></div></div>' * 3 + "</div>", plus)),
    state("erro", "Erro ao carregar", "O servidor não respondeu e não há nada guardado", center("Pedidos", "cloud-off", "Não conseguimos abrir a fila", "Os pedidos estão guardados. Tente de novo em instantes.", btn("Tentar de novo", attrs='data-state-to="carregando"'), kind="screen-error"), "Tela inteira (T5)."),
    state("longo", "Textos longos", "Nomes, valores e números no limite", queue([LONG, O[1]], names=("Todos 128", "Novos 99", "Em andamento 24", "Prontos 5"))),
    state("no-app", "No app", "Mesma fila, no aplicativo", queue(app=True), "O app tem só a operação do dia: sem edição de cardápio nem configuração."),
])

acc = EV[:2]; con = EV[:3]
g.page("order", "Detalhe do pedido", "Tudo o que a cozinha e o balcão precisam saber de um pedido.", "Ação principal: o próximo passo. Só aparecem as ações possíveis naquele momento.", [
    state("recebido", "Recebido", "Abriu um pedido novo", order("Recebido", btn("Aceitar pedido", attrs='data-state-to="aceito"') + btn("Recusar", "danger-text", 'data-state-to="recusar"'), pay_note=CHECK)),
    state("aceito", "Aceito, Pix a conferir", "Aceitou antes de o Pix cair", order("Aceito", btn("Confirmar Pix recebido", attrs='data-state-to="confirmar"') + btn("Cancelar", "danger-text", 'data-state-to="cancelar"'), events=acc, pay_note=CHECK + " O preparo começa depois da confirmação.")),
    state("confirmar", "Confirmar o Pix", "Tocou em Confirmar Pix recebido", order("Aceito", btn("Confirmar Pix recebido"), g.dialog("O Pix de R$ 64,80 caiu na sua conta?", "Confira no extrato do banco. Comprovante enviado pelo cliente pode ser falso.", "Ainda não", "Sim, recebi"), events=acc), "Diálogo (T6), porque confirmar libera o preparo."),
    state("pago", "Aceito, Pix confirmado", "Confirmou o Pix", order("Aceito", btn("Começar preparo", attrs='data-state-to="preparo"') + btn("Cancelar", "danger-text", 'data-state-to="cancelar"'), events=con, paid=True)),
    state("preparo", "Em preparo", "Começou o preparo", order("Em preparo", btn("Marcar como pronto", attrs='data-state-to="pronto"') + btn("Cancelar", "danger-text", 'data-state-to="cancelar"'), events=EV[:4], paid=True, note="Tocar o interfone do 32. Mandar o molho separado.")),
    state("pronto", "Pronto para entrega", "Marcou como pronto", order("Pronto", btn("Saiu para entrega", attrs='data-state-to="saiu"') + btn("Cancelar", "danger-text", 'data-state-to="cancelar"'), events=EV[:5], paid=True)),
    state("saiu", "Saiu, falta receber", "Pagamento em dinheiro na entrega", order("Saiu para entrega", btn("Recebi R$ 64,80 e entreguei", attrs='data-state-to="concluido"') + btn("Cancelar", "danger-text", 'data-state-to="cancelar"'), events=[EV[0], EV[1], *EV[3:]], pay="Dinheiro", pay_note="Levar R$ 35,20 de troco para R$ 100,00."), "Um toque confirma o pagamento e conclui."),
    state("retirada", "Pronto para retirada", "Cliente vem buscar", order("Pronto", btn("Recebi R$ 59,80 e entreguei") + btn("Cancelar", "danger-text", 'data-state-to="cancelar"'), events=[EV[0], EV[1], EV[3], EV[4]], pickup=True, pay="Cartão", pay_note="Cobrar na maquininha da loja.")),
    state("concluido", "Concluído", "Pedido entregue e pago", order("Concluído", "", events=[*EV, ("20h31", "Concluído por Beatriz")], paid=True)),
    state("recusar", "Recusar", "Tocou em Recusar", order("Recebido", btn("Aceitar pedido"), sheet("Recusar o pedido 148?", "O cliente vê o motivo na página de acompanhamento.", ["Item indisponível", "Loja sem condições de atender agora", "Fora da área de entrega", "Pix não pago", "Pedido do cliente", "Outro motivo"], "Item indisponível", "Recusar pedido")), "Pede um motivo antes (T6)."),
    state("outro", "Outro motivo", "Escolheu Outro motivo", order("Recebido", btn("Aceitar pedido"), sheet("Recusar o pedido 148?", "O cliente vê só “Outro motivo”.", ["Item indisponível", "Loja sem condições de atender agora", "Outro motivo"], "Outro motivo", "Recusar pedido", True)), "O texto escrito fica só na loja."),
    state("cancelar", "Cancelar pedido pago", "Tocou em Cancelar com o Pix confirmado", order("Em preparo", btn("Marcar como pronto"), sheet("Cancelar o pedido 148?", "Não dá para desfazer.", ["Pedido do cliente", "Item indisponível", "Loja sem condições de atender agora", "Outro motivo"], "Pedido do cliente", "Cancelar pedido", extra=callout("warning", "Você precisa devolver R$ 64,80", "Faça o Pix de volta pelo seu banco e marque aqui depois.")), events=EV[:4], paid=True), "Diálogo (T6) com a consequência em dinheiro."),
    state("devolucao", "Cancelado, falta devolver", "Pedido pago e cancelado", order("Cancelado", btn("Já devolvi R$ 64,80"), events=[*EV[:4], ("19h50", "Cancelado por Beatriz: pedido do cliente")], refund="Devolver", pay_note="Devolva R$ 64,80 pelo seu banco. A MenuLabs não movimenta o dinheiro.")),
    state("conflito", "Mudou em outro aparelho", "Outra pessoa já avançou o pedido", order("Em preparo", btn("Marcar como pronto"), events=EV[:4], paid=True, notice=callout("info", "João já começou o preparo", "Atualizamos o pedido com a mudança feita em outro aparelho.")), "Aviso fixo (T4)."),
])

# Pedido manual
def mprod(name, price, pic=None, qty=0, out=False):
    c = '<span class="tag">Esgotado</span>' if out else (stepper(qty, name) if qty else f'<button class="add" aria-label="Adicionar {name}">{ico("plus")}</button>')
    return f'<div class="mrow {"out" if out else ""}">{ph(pic, name) if pic else f"""<span class="ph none">{ico("utensils")}</span>"""}<span><b>{name}</b><small class="num">{price}</small></span>{c}</div>'
def find(v="", ph_="Buscar produto"): return f'<div class="field search"><label><span class="control">{ico("search")}<input type="search" aria-label="{ph_}" placeholder="{ph_}" value="{v}"></span></label></div>'
CATS = ["Lanches", "Combos", "Acompanhamentos", "Bebidas"]
def pick(a=1, b=1, out=False, v=""):
    items = [mprod("Duplo bacon", "R$ 36,90", "bacon", a), mprod("Brasa clássico", "R$ 28,90", "classico"), mprod("Combo brasa com fritas", "R$ 42,90", "combo"), mprod("Fritas da casa", "R$ 18,90", "fritas", b, out), mprod("Limonada", "R$ 9,90")]
    return f'{find(v)}{chips(CATS)}<div class="mlist">{"".join(items)}</div>'
def manual(body, bar, notice="", extra="", title="Novo pedido", back="queue/tela/fila"): return shell("Pedidos", title, f'<div class="pad two-col">{notice}{body}</div>', back=back, bar=bar, extra=extra)
def fill(pickup=False, errs=False, notice="", few=False, bad=False):
    seg = f'<div class="segmented wide"><button aria-pressed="{"false" if pickup else "true"}">{ico("bike")}Entrega</button><button aria-pressed="{"true" if pickup else "false"}">{ico("store")}Retirada</button></div>'
    who = f'<section class="box"><h2>Cliente</h2>{field("Nome", "" if errs else "Paulo Lima", err="Informe o nome do cliente." if errs else "")}{field("Celular (opcional)", "" if pickup else "(16) 99765-4321", "Sem ele, você não consegue avisar pelo WhatsApp.", kind="tel")}</section>'
    where = "" if pickup else (f'<section class="box"><h2>Endereço</h2><div class="field"><label>Bairro<span class="control"><select><option>Centro</option></select>{ico("chevron-down")}</span></label><div class="help">Entrega neste bairro: R$ 5,00</div></div>'
                               f'<div class="two-f">{field("Rua", "" if errs else "Rua XV de Novembro", err="Informe a rua." if errs else "")}{field("Número", "" if errs else "88", err="Informe o número." if errs else "")}</div></section>')
    pays = '<section class="box"><h2>Pagamento</h2><div class="opts">' + opt("Pix", "", "radio", True, gid="mp") + opt("Dinheiro", "", "radio", gid="mp") + opt("Cartão", "", "radio", gid="mp") + "</div></section>"
    sub, last = ("R$ 9,90", "R$ 14,90") if few else ("R$ 55,80", "R$ 55,80" if pickup else "R$ 60,80")
    it = '<li><span>1 Limonada</span><b class="num">R$ 9,90</b></li>' if few else f'<li><span>1 Duplo bacon<small>Ao ponto</small></span><b class="num">R$ 36,90</b></li><li class="{"badli" if bad else ""}"><span>1 Fritas da casa{"<small>Acabou agora. Remova para continuar.</small>" if bad else ""}</span><b class="num">R$ 18,90</b></li>'
    summ = f'<section class="box"><h2>Itens</h2><ul class="mini-items">{it}</ul>{btn("Mudar itens", "text", """data-state-to="produtos" """)}{total([("Subtotal", sub), ("Retirada", "Grátis") if pickup else ("Entrega", "R$ 5,00")], last)}</section>'
    return manual(f'<div class="c1">{seg}{who}{where}</div><div class="c2">{pays}{summ}</div>', btn(f'<span>Salvar pedido</span><b class="num">{last}</b>', "wide", 'data-state-to="salvo"'), notice, back="manual/tela/produtos")
go = lambda n, v: btn(f'<span>Continuar com {n}</span><b class="num">{v}</b>', "wide", 'data-state-to="dados"')
g.page("manual", "Pedido manual", "Para lançar o pedido que chegou por telefone ou conversa.", "Ação principal: salvar o pedido em poucos toques. Ele já entra como aceito.", [
    state("produtos", "Escolher produtos", "Tocou em Novo pedido", manual(pick(), go("2 itens", "R$ 55,80"))),
    state("opcoes", "Opções do produto", "O produto tem escolhas", manual(pick(0, 1), go("1 item", "R$ 18,90"), extra=f'<div class="overlay sheet-overlay" data-overlay data-static><div class="sheet" role="dialog" aria-label="Duplo bacon"><h2>Duplo bacon</h2>{g.point()}{g.extras(["Queijo cheddar"])}<div class="sacts">{btn("""<span>Adicionar</span><b class="num">R$ 40,90</b>""", "block wide")}{btn("Voltar", "text block")}</div></div></div>'), "As mesmas regras do site, sem animação."),
    state("busca", "Busca sem resultado", "Nenhum produto com esse nome", manual(f'{find("milk-shake")}<div class="empty"><h2>Nada com “milk-shake”</h2><p>Só dá para lançar o que está no cardápio.</p>{btn("Limpar busca", "secondary")}</div>', go("2 itens", "R$ 55,80"))),
    state("dados", "Entrega", "Escolheu os itens", fill()),
    state("retirada", "Retirada sem telefone", "O cliente vem buscar", fill(True)),
    state("minimo", "Abaixo do mínimo", "Subtotal menor que o mínimo da entrega", fill(few=True, notice=callout("info", "Abaixo do mínimo de R$ 20,00", "Você pode salvar mesmo assim.")), "Só avisa (T4): quem decide é a loja."),
    state("erros", "Campos com erro", "Tocou em Salvar com campos vazios", fill(errs=True), "Erro em cada campo (T1)."),
    state("esgotou", "Item esgotou", "Um item acabou antes de salvar", fill(bad=True, notice=callout("error", "Fritas da casa acabou", "Remova o item ou marque como disponível no cardápio."))),
    state("salvo", "Pedido salvo", "Salvou", queue([("149", "Aceito", "agora", "Paulo Lima", "Entrega, Centro", ["1 Duplo bacon", "1 Fritas da casa"], "R$ 60,80", "Pix a conferir", "Confirmar Pix recebido"), *O], extra=snack("Pedido 149 salvo", ""), names=("Todos 6", "Novos 2", "Em andamento 3", "Prontos 1")), "Aviso rápido (T3). Entra na fila como Aceito, sem tocar o som."),
])

# Histórico
def hist(os, label, tot, n, notice="", extra="", more=False):
    r = '<div class="rows">' + "".join(f'<a class="lrow" href="#order/tela/{"concluido" if s == "Concluído" else "devolucao"}"><strong class="num">{a}</strong><span><b>{w}</b><small>{h}</small></span><span class="rt"><b class="num">{v}</b><small>{s}</small></span></a>' for a, w, h, v, s in os) + "</div>"
    s = f'<section class="sales"><span>{label}</span><strong class="num">{tot}</strong><span>{n}</span></section>' if tot else ""
    return shell("Histórico", "Histórico", f'<div class="pad hist">{notice}{chips(["Hoje", "Ontem", "7 dias", "Escolher datas"])}{s}{r}{btn("Carregar mais", "secondary") if more else ""}</div>', extra=extra)
H = [("143", "Ana Prado", "19h10, Pix", "R$ 64,80", "Concluído"), ("142", "Caio Nunes", "18h58, dinheiro", "R$ 28,90", "Concluído"), ("141", "Joana Reis", "18h41, cartão", "R$ 47,90", "Concluído"), ("140", "Tiago Melo", "18h30, Pix", "R$ 36,90", "Recusado"), ("139", "Paulo Lima", "18h22, Pix", "R$ 33,90", "Cancelado")]
g.page("history", "Histórico e total do dia", "Fechar o caixa e achar um pedido antigo.", "Ação principal: ver quanto vendeu. O total conta só pedidos concluídos.", [
    state("hoje", "Hoje", "Abriu o histórico", hist(H, "Vendido hoje", "R$ 141,60", "3 pedidos concluídos")),
    state("sem-vendas", "Sem vendas hoje", "Nenhum pedido concluído ainda", hist([], "Vendido hoje", "R$ 0,00", "Nenhum pedido concluído ainda")),
    state("periodo", "Período longo", "Escolheu 7 dias", hist([*H, ("138", "Sofia Lima", "ontem, Pix", "R$ 54,80", "Concluído"), ("137", "Igor Dantas", "ontem, dinheiro", "R$ 23,90", "Concluído"), ("136", "Lara Pinto", "ontem, cartão", "R$ 79,80", "Concluído")], "Vendido em 7 dias", "R$ 12.480,30", "284 pedidos concluídos", more=True)),
    state("vazio", "Nada no período", "Sem pedidos nas datas escolhidas", shell("Histórico", "Histórico", f'<div class="pad hist">{chips(["1 a 7 de dezembro", "Hoje", "Ontem", "7 dias"])}<div class="empty"><h2>Sem pedidos nestas datas</h2><p>Escolha outro período para ver os pedidos.</p>{btn("Voltar para hoje", "secondary", """data-state-to="hoje" """)}</div></div>')),
    state("carregando", "Carregando", "Primeira abertura", shell("Histórico", "Histórico", '<div class="pad stack" aria-busy="true"><div class="skeleton" style="height:120px"></div>' + '<div class="skel"><div class="skeleton line" style="width:50%"></div><div class="skeleton line" style="width:70%"></div></div>' * 4 + "</div>")),
    state("erro", "Erro ao carregar", "O servidor não respondeu", center("Histórico", "cloud-off", "Não conseguimos abrir o histórico", "Seus pedidos estão guardados. Tente de novo.", btn("Tentar de novo", attrs='data-state-to="carregando"'), kind="screen-error"), "Tela inteira (T5)."),
    state("offline", "Sem conexão", "A internet caiu com a tela aberta", hist(H, "Vendido até 19h52", "R$ 141,60", "3 pedidos concluídos", callout("warning", "Sem conexão desde 19h52", "Os números podem estar desatualizados."))),
])

# Esgotado e pausa
def sw(name, sub, on=True, dead=False, pic=None): return f'<label class="mrow sw {"" if on else "out"}">{ph(pic, name) if pic else ""}<span><b>{name}</b><small>{sub}</small></span><span class="switch"><input type="checkbox" aria-label="{name} disponível" {"checked" if on else ""} {"disabled" if dead else ""}></span></label>'
def avail(notice="", extra="", fries=True, egg=True, status="open", dead=False, app=False, body=""):
    b = body or (f'{find()}{chips(["Produtos", "Opções", "Esgotados 1" if not (fries and egg) else "Esgotados"])}<div class="mlist"><h2>Lanches</h2>{sw("Duplo bacon", "Disponível", dead=dead, pic="bacon")}{sw("Brasa clássico", "Disponível", dead=dead, pic="classico")}<h2>Acompanhamentos</h2>'
                 f'{sw("Fritas da casa", "Disponível" if fries else "Esgotado", fries, dead, "fritas")}<h2>Opções</h2>{sw("Ovo", "Em Adicionais, usado em 2 produtos" if egg else "Esgotado em 2 produtos", egg, dead)}{sw("Queijo cheddar", "Em Adicionais, usado em 3 produtos", dead=dead)}</div>')
    return shell("Esgotados" if app else "Cardápio", "Esgotados" if app else "Cardápio", f'<div class="pad">{notice}{b}</div>', extra=extra, app=app, status=status)
g.page("availability", "Esgotado e pausa", "Acabou um ingrediente ou a cozinha não dá conta: parar de vender em um toque.", "Ação principal: marcar como esgotado. A mudança vale na hora para os clientes.", [
    state("lista", "Lista", "Abriu a tela", avail()),
    state("produto", "Produto esgotado", "Desligou um produto", avail(fries=False, extra=snack("Fritas da casa esgotada")), "Aviso rápido (T3) com Desfazer."),
    state("opcao", "Opção esgotada", "Desligou uma opção", avail(egg=False, extra=snack("Ovo esgotado em 2 produtos")), "Vale para todos os produtos que usam a opção."),
    state("busca", "Busca sem resultado", "Nada com esse nome", avail(body=f'{find("abacate")}<div class="empty"><h2>Nada com “abacate”</h2><p>Confira o nome ou limpe a busca.</p>{btn("Limpar busca", "secondary")}</div>')),
    state("pausar", "Pausar a loja", "Tocou em Loja aberta", avail(extra=g.dialog("Pausar os pedidos?", "Os clientes veem o cardápio, mas não conseguem enviar. Os 5 pedidos em aberto continuam. A pausa dura até você retomar.", "Voltar", "Pausar pedidos")), "Diálogo (T6), porque para as vendas."),
    state("pausada", "Loja pausada", "Pausou", avail(callout("warning", "A loja está pausada desde 19h30", "Os clientes não conseguem enviar pedidos.", btn("Retomar pedidos", "text", 'data-state-to="lista"')), status="paused"), "Aviso fixo (T4), em todas as telas."),
    state("offline", "Sem conexão", "A internet caiu", avail(callout("error", "Sem conexão desde 19h52", "Espere reconectar para marcar um item."), dead=True), "Aviso fixo (T4)."),
    state("vazio", "Cardápio vazio", "Nenhum produto cadastrado", avail(body=f'<div class="empty"><span class="big">{ico("utensils")}</span><h2>Cadastre o primeiro produto</h2><p>Depois, você marca aqui o que acabou no dia.</p>{btn("Criar produto")}</div>')),
    state("no-app", "No app", "Mesma tela, no aplicativo", avail(app=True), "O app marca esgotado, mas não edita o cardápio."),
])
if __name__ == "__main__":
    print(g.SEEN, sum(g.SEEN.values()))
