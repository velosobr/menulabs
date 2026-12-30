import generate as g
from generate import btn, callout, dialog, field, ico, opt, ph, snack, state, stepper
from panel import center, chips, find, gate, pwd, sheet, shell

g.GROUP = "Painel: configuração"
g.SEEN.clear()

def cfg(title, body, bar=None, back="share/tela/loja", tab="Loja", extra="", notice="", two=False, wide=False):
    bar = btn("Salvar") if bar is None else bar
    return shell(tab, title, f'<div class="pad cfg {"two-col" if two else ""}">{notice}{body}</div>', back=back, bar=bar, extra=extra)
def box(title, body, hint="", aside=""): return f'<section class="box"><div class="ptitle"><h2>{title}</h2>{aside}</div>{f"""<p class="quiet">{hint}</p>""" if hint else ""}{body}</section>'
def toggle(name, sub="", on=True): return f'<label class="mrow sw flat"><span><b>{name}</b><small>{sub}</small></span><span class="switch"><input type="checkbox" aria-label="{name}" {"checked" if on else ""}></span></label>'
def area(label, v="", hint=""): return f'<div class="field"><label>{label}<textarea rows="3">{v}</textarea></label>{f"""<div class="help">{hint}</div>""" if hint else ""}</div>'
def select(label, v, hint=""): return f'<div class="field"><label>{label}<span class="control"><select><option>{v}</option></select>{ico("chevron-down")}</span></label>{f"""<div class="help">{hint}</div>""" if hint else ""}</div>'
def upload(pic=None, label="Foto", st="", shape=""):
    if st == "sending": inner, act = '<span class="up-wait"><span class="spinner"></span>Enviando, 60%</span>', btn("Cancelar", "text")
    elif pic: inner, act = ph(pic, label), btn("Trocar", "secondary slim2") + btn("Remover", "text")
    else: inner, act = f'<span class="up-empty">{ico("image-plus")}JPG, PNG ou WebP</span>', btn("Escolher foto", "secondary slim2")
    err = f'<p class="gerr">{ico("circle-alert")}{st}</p>' if st and st != "sending" else ""
    return f'<div class="upload {shape}"><div class="up {"bad" if err else ""}">{inner}</div><div class="up-act">{act}</div>{err}</div>'
two = lambda a, b: f'<div class="c1">{a}</div><div class="c2">{b}</div>'

# Marca e prévia
def preview(key="burger", cover=True, name=None, logo=True):
    s = g.STORES[key]
    top = ph(s["cover"], "Prévia da capa", "cover") if cover else '<span class="cover plain"></span>'
    return (f'<div class="prev" data-theme-panel="light"><div class="app store s-{key}">{top}<header class="sheet-head"><span class="logo">{s["mono"]}</span><h1>{name or s["name"]}</h1><p>{s["line"]}</p></header>'
            f'<div class="prev-b"><button class="chip" aria-pressed="true">{s["cats"][0]}</button><button class="chip" aria-pressed="false">Bebidas</button></div><div class="prev-b">{btn("Ver carrinho", "block")}</div></div></div>')
def colors(sel, code):
    return ('<div class="sws" role="group" aria-label="Cor da loja">' + "".join(f'<button class="sw-c s-{k}" aria-label="{n}" aria-pressed="{"true" if k == sel else "false"}">{ico("check") if k == sel else ""}</button>' for k, n in [("burger", "Vermelho"), ("marmita", "Verde"), ("acai", "Roxo"), ("pizza", "Amarelo")]) + f'</div>{field("Ou informe o código da cor", code)}')
def link(v="brasa-27", err="", hint="menulabs.example/brasa-27"): return field("Link da loja", v, hint, err)
def brand(key="burger", code="#C62E1F", cover=True, lnk=None, notice="", extra="", anim=True, note="", up=""):
    s = g.STORES[key]
    left = (box("Nome e link", field("Nome da loja", s["name"]) + (lnk or link(s["name"].lower().replace(" ", "-"), hint="menulabs.example/" + s["name"].lower().replace(" ", "-"))) + field("WhatsApp da loja (opcional)", "(16) 99700-1122", "Sem ele, o cliente não vê o botão de conversa.", kind="tel")) + box("Cor", colors(key, code) + note, "O texto dos botões se ajusta para ficar legível.")
            + box("Imagens", upload(None, "Logo", shape="round") + upload(s["cover"] if cover else None, "Foto de capa", up), "Logo quadrado e capa deitada.")
            + box("Montagem animada", toggle("Usar animação", "O cliente vê o produto sendo montado. Preços e opções não mudam.", anim)))
    return cfg("Marca da loja", two(left, box("Como o cliente vê", preview(key, cover))), two=True, notice=notice, extra=extra).replace("<b>Brasa 27</b>", f'<b>{s["name"]}</b>')

# Assistente
def step(n, title, text, body, go="Continuar", skip="", notice="", left=False):
    bars = "".join(f'<i class="{"on2" if i < n else ""}"></i>' for i in range(6))
    s = btn(skip, "text block") if skip else ""
    return (f'<div class="app panel gate wiz"><div class="gbox"><div class="wtop"><span class="lockup">{g.MARK}MenuLabs</span><span class="quiet">Passo {n} de 6</span></div><div class="wbar" role="img" aria-label="Passo {n} de 6">{bars}</div>'
            f'<h1>{title}</h1><p class="muted">{text}</p>{notice}<div class="gform">{body}{btn(go, "block")}{s}</div></div></div>')
prod_min = lambda: upload("bacon", "Foto") + field("Nome do produto", "Duplo bacon") + field("Preço", "R$ 36,90")
g.page("onboarding", "Criação da loja", "Da conta nova ao link pronto, no celular e em poucos minutos.", "Ação principal: continuar. Cada passo é salvo, então dá para parar e voltar.", [
    state("nome", "1. Nome e link", "Acabou de criar a conta", step(1, "Como sua loja se chama?", "O link é o que você vai mandar para os clientes.", field("Nome da loja", "Brasa 27") + link())),
    state("link-ocupado", "Link ocupado", "Outra loja já usa o endereço", step(1, "Como sua loja se chama?", "O link é o que você vai mandar para os clientes.", field("Nome da loja", "Brasa 27") + link(err="Este link já é usado. Tente brasa-27-centro.")), "Erro no campo (T1), com uma sugestão."),
    state("marca", "2. Marca", "Continuou", step(2, "Escolha a cara da loja", "Você pode mudar tudo depois.", colors("burger", "#C62E1F") + preview(), skip="Fazer depois")),
    state("produto", "3. Primeiro produto", "Continuou", step(3, "Cadastre o primeiro produto", "Um já basta para começar.", prod_min())),
    state("horario", "4. Horários", "Continuou", step(4, "Quando a loja abre?", "Fora do horário, o cliente monta o pedido e envia quando abrir.", '<div class="days">' + "".join(f'<button class="chip" aria-pressed="{"true" if i > 0 else "false"}">{d}</button>' for i, d in enumerate(["Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"])) + f'</div><div class="two-f even">{field("Abre", "18:00")}{field("Fecha", "23:00")}</div><p class="quiet">Dá para ter horários diferentes por dia depois.</p>')),
    state("entrega", "5. Entrega", "Continuou", step(5, "Como o cliente recebe?", "Escolha pelo menos uma forma.", toggle("Entrega", "Taxa única para começar") + field("Taxa de entrega", "R$ 5,00") + toggle("Retirada na loja", "Precisa do endereço da loja", False))),
    state("pagamento", "6. Pagamento", "Continuou", step(6, "Como você recebe?", "O dinheiro vai direto para você. A MenuLabs não cobra nem repassa.", toggle("Pix") + field("Chave Pix", "00000000-0000-4000-8000-000000000000", "Prefira uma chave aleatória: ela aparece para quem paga.") + f'<div class="two-f even">{field("Quem recebe", "Beatriz Dias")}{field("Cidade", "Araraquara")}</div>' + toggle("Dinheiro") + toggle("Cartão na entrega", "Na sua maquininha", False), "Abrir a loja")),
    state("pronta", "Loja pronta", "Terminou os passos", gate("Sua loja está no ar", "Mande o link para os seus clientes.", f'<p class="linkbox">menulabs.example/brasa-27</p>{btn(ico("copy") + "Copiar link", "block")}{btn(ico("message-circle") + "Enviar no WhatsApp", "outline block")}{btn("Ir para os pedidos", "text block", """data-goto="queue/tela/vazia" """)}')),
    state("retomar", "Voltou depois", "Parou no meio e entrou de novo", step(3, "Cadastre o primeiro produto", "Um já basta para começar.", prod_min(), notice=callout("info", "Que bom que você voltou", "Nome, link e marca já estão salvos.")), "Aviso fixo (T4)."),
])

# Cardápio
def mitem(name, price, pic=None, on=True, star=False, drag=False):
    p = ph(pic, name) if pic else f'<span class="ph none">{ico("utensils")}</span>'
    end = f'<span class="grip" role="img" aria-label="Arraste para mudar a ordem">{ico("grip-vertical")}</span>' if drag else f'<span class="switch"><input type="checkbox" aria-label="{name} disponível" {"checked" if on else ""}></span>'
    mv = f'<button class="icon-btn" aria-label="Subir {name}">{ico("arrow-up")}</button><button class="icon-btn" aria-label="Descer {name}">{ico("arrow-down")}</button>' if drag else ""
    s = '<span class="tag need">Destaque</span>' if star else ""
    return f'<div class="mrow {"" if on else "out"}">{p}<a class="mlink" href="#editor/tela/editar"><b>{name}</b><small class="num">{price if on else "Esgotado"}</small>{s}</a>{mv}{end}</div>'
def cat(name, items, drag=False): return f'<section class="catg"><div class="ptitle"><h2>{name}</h2><button class="icon-btn" aria-label="Opções de {name}">{ico("ellipsis")}</button></div><div class="mlist">{"".join(items)}</div></section>'
def menu(drag=False, notice="", extra="", long=False, bar=""):
    a = [mitem("Duplo bacon" if not long else "Hambúrguer artesanal de costela com queijo coalho, geleia de pimenta e cebola caramelizada", "R$ 36,90" if not long else "R$ 1.248,90", "bacon", star=True, drag=drag), mitem("Brasa clássico", "R$ 28,90", "classico", drag=drag), mitem("Combo brasa com fritas", "R$ 42,90", "combo", drag=drag)]
    b = [mitem("Fritas da casa", "R$ 18,90", "fritas", on=drag, drag=drag)]
    c = [mitem("Limonada", "R$ 9,90", drag=drag)]
    tools = "" if drag else f'{find()}<div class="brow">{btn(ico("arrow-up-down") + "Mudar a ordem", "outline slim2", """data-state-to="ordem" """)}{btn(ico("folder-plus") + "Nova categoria", "outline slim2", """data-state-to="categoria" """)}</div>'
    return shell("Cardápio", "Mudar a ordem" if drag else "Cardápio", f'<div class="pad">{notice}{tools}{cat("Lanches", a, drag)}{cat("Acompanhamentos", b, drag)}{cat("Bebidas", c, drag)}</div>', "" if drag else btn(ico("plus") + "<span>Novo produto</span>", "slim", 'aria-label="Novo produto" data-goto="editor/tela/novo"'), extra=extra, back="menu/tela/lista" if drag else "", bar=bar)
def csheet(title, body, go, danger=False): return f'<div class="overlay sheet-overlay" data-overlay data-static><div class="sheet" role="dialog" aria-label="{title}"><h2>{title}</h2>{body}<div class="sacts">{btn(go, "block" + (" danger" if danger else ""))}{btn("Voltar", "text block")}</div></div></div>'
g.page("menu", "Lista do cardápio", "A aba Cardápio na web: organizar, editar e marcar esgotado no mesmo lugar.", "Ação principal: criar ou abrir um produto. A chave marca o esgotado na hora.", [
    state("lista", "Com produtos", "Abriu o cardápio", menu()),
    state("ordem", "Mudar a ordem", "Tocou em Mudar a ordem", menu(True, bar=btn("Salvar ordem", attrs='data-state-to="lista"')), "Arrastar ou usar as setas: as duas formas funcionam, também com leitor de tela."),
    state("categoria", "Nova categoria", "Tocou em Nova categoria", menu(extra=csheet("Nova categoria", field("Nome", "Sobremesas"), "Criar categoria"))),
    state("excluir", "Excluir categoria com produtos", "Tentou excluir Lanches", menu(extra=dialog("Mova os produtos antes", "Lanches tem 3 produtos. Mova ou exclua os produtos para poder excluir a categoria.", "Voltar", "Ver produtos")), "Diálogo (T6). Nada é apagado por engano."),
    state("vazio", "Cardápio vazio", "Nenhum produto", center("Cardápio", "utensils", "Comece pelo que mais vende", "Cadastre um produto com foto e preço. Depois você organiza em categorias.", btn("Criar produto", attrs='data-goto="editor/tela/novo"'))),
    state("conflito", "Mudou em outro aparelho", "Outra pessoa editou o cardápio", menu(notice=callout("info", "O cardápio mudou em outro aparelho", "Já mostramos a versão mais nova. Refaça a ordem, se precisar.")), "Aviso fixo (T4)."),
    state("longo", "Nomes longos", "Textos no limite", menu(long=True)),
    state("erro", "Erro ao carregar", "O servidor não respondeu", center("Cardápio", "cloud-off", "Não conseguimos abrir o cardápio", "Seus produtos estão guardados. Tente de novo.", btn("Tentar de novo"), kind="screen-error"), "Tela inteira (T5)."),
])

# Editor de produto
def grow(name, rule, n): return f'<a class="lrow flat" href="#groups/tela/editar"><span><b>{name}</b><small>{rule}</small></span><span class="rt"><small>{n}</small></span>{ico("chevron-right")}</a>'
def editor(new=False, sizes=False, errs=False, up="", notice="", extra="", anim=False, title=None):
    pic = None if new else ("acai" if anim else "bacon")
    nm = "" if new or errs else ("Açaí no copo" if anim else "Duplo bacon")
    price = ('<div class="sizes">' + "".join(f'<div class="two-f szr">{field("Tamanho", a)}{field("Preço", b)}<button class="icon-btn" aria-label="Remover {a}">{ico("trash-2")}</button></div>' for a, b in [("300 ml", "R$ 16,00"), ("500 ml", "R$ 20,00"), ("700 ml", "R$ 26,00")]) + f'</div>{btn(ico("plus") + "Adicionar tamanho", "text")}') if sizes else field("Preço", "" if new or errs else "R$ 36,90", err="Informe o preço." if errs else "") + btn("Vender por tamanho", "text")
    left = (box("Foto", upload(pic, "Foto do produto", up)) + box("Básico", field("Nome", nm, err="Informe o nome do produto." if errs else "") + area("Descrição (opcional)", "" if new else ("Açaí batido na hora." if anim else "Duas carnes, cheddar, bacon crocante e cebola roxa.")) + select("Categoria", "Copos" if anim else "Lanches"))
            + box("Preço", price))
    model = (f'<div class="opts">{opt("Copo de açaí", "Cada opção cai no copo", "radio", True, gid="md")}{opt("Sem desenho", "Lista simples de opções", "radio", gid="md")}</div><div class="cupbox">{g.cup(1)}</div>' if anim else select("Desenho da montagem", "Sem desenho", "Hoje temos um modelo: copo de açaí."))
    grp = "" if new else (grow("Acompanhamentos", "Até 6, com 3 inclusos", "5 opções") if anim else grow("Ponto da carne", "Escolha 1", "2 opções") + grow("Adicionais", "Até 2", "4 opções") + grow("Molhos", "Até 3, com 1 incluso", "3 opções"))
    right = (box("Opções", grp + btn(ico("plus") + "Novo grupo de opções", "text", 'data-goto="groups/tela/novo"'), "O que o cliente escolhe: ponto, adicionais, molhos.") + box("Alergênicos", area("O que este produto contém (opcional)", "" if new else "Pode conter leite e castanhas." if anim else "Contém glúten, leite e ovo.", "Aparece para o cliente antes de pedir."))
             + box("Montagem", model) + box("Destaque", toggle("Destacar em " + ("Copos" if anim else "Lanches"), "Aparece primeiro, com a foto grande. Um por categoria.", not new)) + ("" if new else btn(ico("trash-2") + "Excluir produto", "danger-text", 'data-state-to="excluir"')))
    return cfg(title or ("Novo produto" if new else "Editar produto"), two(left, right), btn("Criar produto" if new else "Salvar", attrs='data-goto="menu/tela/lista"'), "menu/tela/lista", "Cardápio", extra, notice, True)
g.page("editor", "Editor de produto", "Foto, preço e o que o cliente pode escolher.", "Ação principal: salvar. Só nome, categoria e preço são obrigatórios.", [
    state("editar", "Editar", "Tocou em um produto", editor()),
    state("novo", "Novo produto", "Tocou em Novo produto", editor(True)),
    state("tamanhos", "Preço por tamanho, com animação", "Produto com tamanhos e desenho pronto", editor(sizes=True, anim=True), "A prévia mostra o desenho com as opções do produto.", ".c1 .box:last-child"),
    state("erros", "Campos com erro", "Salvou sem nome e sem preço", editor(errs=True, notice=callout("error", "Corrija 2 campos para salvar", "Nome e preço.")), "Erro no campo (T1) e resumo no topo (T2)."),
    state("enviando", "Enviando a foto", "Escolheu uma foto", editor(up="sending")),
    state("foto-recusada", "Foto recusada", "Arquivo grande demais ou de outro tipo", editor(up="Esta foto passa do tamanho aceito. Escolha uma menor.", new=False), "Erro no campo (T1). A foto anterior continua valendo."),
    state("destaque", "Trocar o destaque", "Já existe outro destaque na categoria", editor(extra=dialog("Trocar o destaque de Lanches?", "Hoje é o Brasa clássico. Ele volta ao tamanho comum.", "Manter o atual", "Destacar Duplo bacon")), "Diálogo (T6), porque muda outro produto."),
    state("sair", "Sair sem salvar", "Voltou com mudanças", editor(extra=dialog("Sair sem salvar?", "As mudanças no Duplo bacon serão perdidas.", "Descartar", "Continuar editando")), "Diálogo (T6)."),
    state("conflito", "Mudou em outro aparelho", "Outra pessoa salvou antes", editor(extra=dialog("João mudou este produto agora", "Para não apagar o que ele fez, abra a versão nova e refaça a sua mudança.", "Continuar aqui", "Abrir a versão nova")), "Diálogo (T6)."),
    state("excluir", "Excluir produto", "Tocou em Excluir", editor(extra=csheet("Excluir o Duplo bacon?", '<p>Ele sai do cardápio. Os pedidos antigos não mudam. Se acabou só hoje, marque como esgotado.</p>', "Excluir produto", True)), "Pede confirmação (T6), porque não dá para desfazer."),
])

# Grupos de opções
def orow(n, p, on=True): return f'<div class="orow">{field("Opção", n)}{field("Preço a mais", p)}<span class="switch"><input type="checkbox" aria-label="{n} disponível" {"checked" if on else ""}></span><button class="icon-btn" aria-label="Remover {n}">{ico("trash-2")}</button></div>'
def groupf(new=False, err=False, sizes=False, extra="", out=False, empty=False):
    say = "O cliente pode escolher até 3. A mais cara sai de graça." if not sizes else "O cliente escolhe até 6. As 3 mais caras saem de graça."
    if new: say = "O cliente escolhe 1, e não pode deixar em branco."
    rules = (toggle("Obrigatório", "O cliente precisa escolher", new) + f'<div class="cnt"><span>No máximo</span>{stepper(1 if new or err else 6 if sizes else 3, "máximo")}</div><div class="cnt"><span>Grátis</span>{stepper(0 if new else 2 if err else 3 if sizes else 1, "grátis")}</div>' + ("" if new else toggle("Pode repetir a mesma", "Como duas porções do mesmo molho", True))
             + (f'<p class="gerr">{ico("circle-alert")}As grátis não podem passar do máximo.</p>' if err else f'<p class="say">{ico("eye")}<span><b>Como fica para o cliente</b>{say}</span></p>'))
    ops = f'<div class="empty slimempty"><p>Adicione pelo menos uma opção.</p></div>' if empty else (orow("Ao ponto", "Grátis") + orow("Bem passada", "Grátis") if new else orow("Granola", "R$ 2,00") + orow("Banana", "R$ 2,00") + orow("Morango", "R$ 3,00") if sizes else orow("Molho da casa", "R$ 2,00") + orow("Barbecue", "R$ 2,00", not out) + orow("Picante", "R$ 2,50"))
    per = box("Limites por tamanho", '<div class="lim">' + "".join(f'<div class="cnt"><span><b>{n}</b><small>{h}</small></span>{stepper(m, "máximo em " + n)}</div>' for n, m, h in [("300 ml", 4, "2 grátis"), ("500 ml", 6, "3 grátis"), ("700 ml", 8, "4 grátis")]) + "</div>", "Use só se um tamanho aceitar mais opções que outro.") if sizes else ""
    return cfg("Novo grupo" if new else "Grupo de opções", two(box("Nome", field("Nome do grupo", "Ponto da carne" if new else "Acompanhamentos" if sizes else "Molhos")) + box("Quantas o cliente escolhe", rules) + per, box("Opções", ops + btn(ico("plus") + "Adicionar opção", "text"), "A chave marca a opção como esgotada.") + ("" if new else btn(ico("trash-2") + "Excluir grupo", "danger-text", 'data-state-to="excluir"'))), btn("Salvar grupo", attrs='data-goto="editor/tela/editar"'), "editor/tela/editar", "Cardápio", extra, two=True)
g.page("groups", "Grupos de opções", "Mínimo, máximo e inclusos sem jargão: uma frase mostra o que o cliente vai ver.", "Ação principal: salvar o grupo.", [
    state("editar", "Editar", "Abriu um grupo", groupf()),
    state("novo", "Novo grupo obrigatório", "Criou um grupo de escolha única", groupf(new=True)),
    state("tamanhos", "Limite por tamanho", "O produto tem tamanhos", groupf(sizes=True), look=".c1 .box:last-child"),
    state("esgotada", "Opção esgotada", "Desligou uma opção", groupf(out=True, extra=snack("Barbecue esgotado")), "Aviso rápido (T3) com Desfazer.", ".c2"),
    state("erro", "Limites que não fecham", "Mais grátis do que o máximo", groupf(err=True), "Erro junto do campo (T1)."),
    state("sem-opcoes", "Sem opções", "Salvou um grupo vazio", groupf(new=True, empty=True), "Pede pelo menos uma opção antes de salvar.", ".c2"),
    state("excluir", "Excluir grupo", "Tocou em Excluir", groupf(extra=csheet("Excluir o grupo Molhos?", "<p>As 3 opções saem do Duplo bacon. Os pedidos antigos não mudam.</p>", "Excluir grupo", True)), "Pede confirmação (T6)."),
])

g.page("brand", "Marca da loja", "Nome, link, cor, logo e capa, com a prévia ao lado.", "Ação principal: salvar. A prévia muda junto com as escolhas.", [
    state("marca", "Marca completa", "Abriu a tela", brand()),
    state("clara", "Cor clara", "Escolheu um amarelo", brand("pizza", "#F2B01E", note=callout("info", "Texto preto nos botões", "Com esta cor, o branco ficaria difícil de ler."))),
    state("sem-imagens", "Sem logo e sem capa", "Loja nova", brand("marmita", "#1F7A3D", cover=False), "As iniciais viram o logo, e o topo usa a cor da loja."),
    state("link", "Mudar o link", "Trocou o endereço de uma loja já divulgada", brand(lnk=link("brasa-27-centro", hint="menulabs.example/brasa-27-centro"), extra=dialog("Mudar o link da loja?", "Quem tiver o link antigo e o QR code impresso não encontra mais a loja.", "Manter o atual", "Mudar o link")), "Diálogo (T6)."),
    state("ocupado", "Link ocupado", "Outra loja usa o endereço", brand(lnk=link(err="Este link já é usado. Tente brasa-27-centro.")), "Erro no campo (T1)."),
    state("foto", "Capa recusada", "A imagem não serve", brand(up="Este arquivo não é uma imagem. Use JPG, PNG ou WebP."), look=".upload:not(.round)"),
    state("sem-animacao", "Animação desligada", "Desligou a montagem animada", brand("acai", "#6B2C91", anim=False), look=".sw"),
])

# Loja e compartilhar
def hub(notice="", missing=False):
    it = [("palette", "Marca da loja", "Nome, link, WhatsApp, cor e capa", "brand/tela/marca"), ("share-2", "Compartilhar", "Link e QR code", "share/tela/compartilhar"), ("clock", "Horários", "Falta informar" if missing else "Aberto hoje até 23h", "hours/tela/semana"), ("bike", "Entrega e retirada", "R$ 5,00 a R$ 8,00, por bairro", "delivery/tela/bairros"), ("wallet", "Pagamento", "Falta informar" if missing else "Pix, dinheiro e cartão", "payment/tela/pagamento"), ("user-round", "Conta e dados", "Exportar, clientes e exclusão", "account/tela/conta")]
    return shell("Loja", "Loja", f'<div class="pad">{notice}<div class="hub">' + "".join(f'<a class="lrow flat" href="#{to}"><span class="hico">{ico(i)}</span><span><b>{t}</b><small>{d}</small></span>{ico("chevron-right")}</a>' for i, t, d, to in it) + '</div></div>', status="closed" if missing else "open")
def share(notice="", extra="", dead=False):
    d = "disabled" if dead else ""
    return cfg("Compartilhar", two(box("Link da loja", f'<p class="linkbox">menulabs.example/brasa-27</p><div class="brow">{btn(ico("copy") + "Copiar link", "", """data-state-to="copiado" """ + d)}{btn(ico("message-circle") + "Enviar no WhatsApp", "outline", d)}</div>', "Mande na conversa, na bio do Instagram ou no Google."), box("QR code", f'<div class="qrbox">{g.qr()}</div>{btn(ico("download") + "Baixar para imprimir", "secondary", d)}', "Para o balcão, a embalagem ou o cardápio de papel.")), "", two=True, notice=notice, extra=extra)
g.page("share", "Loja e compartilhar", "A aba Loja reúne a configuração. Compartilhar é o caminho até o primeiro pedido.", "Ação principal: copiar o link.", [
    state("loja", "Aba Loja", "Tocou em Loja", hub()),
    state("falta", "Falta configurar", "A loja ainda não recebe pedidos", hub(callout("warning", "Sua loja ainda não recebe pedidos", "Falta informar os horários e uma forma de pagamento.", btn("Informar horários", "text", 'data-goto="hours/tela/vazio"')), True), "Aviso fixo (T4), com o próximo passo."),
    state("compartilhar", "Compartilhar", "Abriu Compartilhar", share()),
    state("copiado", "Link copiado", "Tocou em Copiar link", share(extra=snack("Link copiado", "")), "Aviso rápido (T3)."),
    state("sem-produto", "Loja sem produtos", "Ainda não há o que vender", share(callout("warning", "Cadastre um produto primeiro", "Quem abrir o link agora vai ver um cardápio vazio.", btn("Criar produto", "text", 'data-goto="editor/tela/novo"')))),
])

# Horários
def day(name, slots, err=""):
    sl = "".join(f'<div class="slot">{field("Abre", a)}{field("Fecha", b, hint=h)}<button class="icon-btn" aria-label="Remover horário de {name}">{ico("trash-2")}</button></div>' for a, b, h in slots)
    e = f'<p class="gerr">{ico("circle-alert")}{err}</p>' if err else ""
    return f'<section class="box dayb"><div class="ptitle"><h2>{name}</h2><span class="switch"><input type="checkbox" aria-label="Abrir {name}" {"checked" if slots else ""}></span></div>{sl or "<p class=quiet>Fechado</p>"}{e}{btn(ico("plus") + "Outro horário", "text") if slots else ""}</section>'
N = [("18:00", "23:00", "")]
W = ["Terça", "Quarta", "Quinta"]
def hours(days, notice="", extra=""): return cfg("Horários", f'<div class="brow">{btn(ico("copy") + "Copiar um dia para outros", "outline slim2", """data-state-to="copiar" """)}</div><div class="dgrid">{"".join(days)}</div>', notice=notice, extra=extra)
g.page("hours", "Horários", "Quando a loja recebe pedidos.", "Ação principal: salvar os horários.", [
    state("semana", "Semana", "Abriu a tela", hours([day("Segunda", []), *[day(w, N) for w in W], day("Sexta", [("18:00", "01:00", "Do dia seguinte")]), day("Sábado", [("11:30", "15:00", ""), ("18:00", "01:00", "Do dia seguinte")]), day("Domingo", N)]), "Horário que passa da meia-noite avisa que é do dia seguinte."),
    state("vazio", "Sem horários", "Loja nova", hours([day(w, []) for w in ["Segunda", *W, "Sexta", "Sábado", "Domingo"]], callout("warning", "A loja fica fechada o tempo todo", "Ligue os dias em que você atende.")), "Aviso fixo (T4)."),
    state("sobrepostos", "Horários sobrepostos", "Dois horários do mesmo dia se cruzam", hours([day("Sábado", [("11:30", "19:00", ""), ("18:00", "23:00", "")], "Estes horários se cruzam entre 18:00 e 19:00."), day("Domingo", N)]), "Erro junto do dia (T1)."),
    state("copiar", "Copiar para outros dias", "Tocou em Copiar um dia", hours([day("Segunda", []), *[day(w, N) for w in W]], extra=csheet("Copiar horários de terça", '<div class="opts">' + "".join(opt(d, "", on=d in ("Quarta", "Quinta"), gid="cp") for d in ["Segunda", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"]) + "</div>", "Copiar para 2 dias"))),
    state("salvo", "Salvo", "Tocou em Salvar", hours([day("Segunda", []), *[day(w, N) for w in W]], extra=snack("Horários salvos", "")), "Aviso rápido (T3)."),
])

# Entrega
def hood(n, v): return f'<div class="mrow flat"><span><b>{n}</b></span><b class="num">{v}</b><button class="icon-btn" aria-label="Editar {n}">{ico("pencil")}</button><button class="icon-btn" aria-label="Remover {n}">{ico("trash-2")}</button></div>'
def deliver(by=True, on=True, pick=True, addr=True, notice="", extra="", long=False, none=False):
    seg = f'<div class="segmented wide"><button aria-pressed="{"false" if by else "true"}" data-state-to="fixa">Taxa única</button><button aria-pressed="{"true" if by else "false"}" data-state-to="bairros">Por bairro</button></div>'
    L = [("Centro", "R$ 5,00"), ("Jardim América", "R$ 5,00"), ("Vila Nova", "R$ 8,00")] + ([("Residencial Jardim das Palmeiras Imperiais, segunda etapa", "R$ 12,00"), ("Distrito Industrial", "Grátis")] if long else [])
    fee = (f'<div class="hoods">{"".join(hood(*x) for x in L)}</div>{btn(ico("plus") + "Adicionar bairro", "text", """data-state-to="novo" """)}' if not none else f'<div class="empty slimempty"><p>Nenhum bairro ainda. Quem mora fora da lista não consegue pedir entrega.</p>{btn("Adicionar bairro", "secondary")}</div>') if by else field("Taxa de entrega", "R$ 5,00", "Use R$ 0,00 para entrega grátis. O cliente digita o bairro.")
    a = field("Rua e número", "Av. Central, 450" if addr else "", err="" if addr else "Informe o endereço para oferecer retirada.") + field("Bairro e cidade", "Centro, Araraquara" if addr else "")
    return cfg("Entrega e retirada", two(box("Entrega", toggle("Oferecer entrega", "", on) + (seg + fee + field("Pedido mínimo", "R$ 20,00", "Só produtos, sem a taxa. Não vale para retirada.") if on else "")), box("Retirada", toggle("Oferecer retirada", "O cliente vê o endereço da loja", pick) + (a if pick else ""))), two=True, notice=notice, extra=extra)
g.page("delivery", "Entrega e retirada", "Onde a loja entrega, quanto cobra e onde o cliente retira.", "Ação principal: salvar.", [
    state("bairros", "Taxa por bairro", "Cobra um valor para cada bairro", deliver()),
    state("fixa", "Taxa única", "Cobra o mesmo valor de todos", deliver(False)),
    state("novo", "Novo bairro", "Tocou em Adicionar bairro", deliver(extra=csheet("Novo bairro", field("Nome do bairro", "Santa Angelina") + field("Taxa", "R$ 7,00"), "Adicionar"))),
    state("sem-bairro", "Nenhum bairro", "Escolheu por bairro e não cadastrou nenhum", deliver(none=True)),
    state("sem-endereco", "Retirada sem endereço", "Ligou a retirada sem informar onde", deliver(addr=False), "Erro no campo (T1).", ".c2"),
    state("nenhuma", "Nenhuma forma", "Desligou entrega e retirada", deliver(on=False, pick=False, notice=callout("error", "Escolha pelo menos uma forma", "Sem entrega nem retirada, ninguém consegue pedir.")), "Impede salvar (T4)."),
    state("longo", "Muitos bairros", "Nomes longos e entrega grátis", deliver(long=True)),
])

# Pagamento
def pays(pix=True, pix_id="00000000-0000-4000-8000-000000000000", hint="Chave aleatória. É a mais segura para divulgar.", errs=False, notice="", extra="", warn="", methods=True):
    pf = field("Chave Pix", "" if errs else pix_id, hint, "Informe a chave Pix." if errs else "") + warn + f'<div class="two-f even">{field("Quem recebe", "Beatriz Aparecida Dias de Oliveira" if errs else "Beatriz Dias", "Como está no banco", "Use até 25 letras." if errs else "")}{field("Cidade", "" if errs else "Araraquara", err="Informe a cidade." if errs else "")}</div>'
    return cfg("Pagamento", two(box("Pix", toggle("Aceitar Pix", "Direto para a sua conta", pix) + (pf if pix else "")), box("Na entrega ou retirada", toggle("Dinheiro", "O cliente informa o troco", methods) + toggle("Cartão", "Débito ou crédito, na sua maquininha", methods)) + box("Para sua segurança", '<ul class="tips"><li>Confira cada Pix no extrato do banco, nunca pelo comprovante.</li><li>Trocar a chave pede a sua senha e fica registrado.</li><li>A MenuLabs nunca pede a sua chave ou senha por mensagem.</li></ul>')), two=True, notice=notice, extra=extra)
ask = lambda e="": csheet("Confirme a sua senha", f'<p>A chave Pix define para onde vai o dinheiro. Por isso, pedimos a senha de novo.</p>{pwd("Senha", "" if not e else "1234", err=e)}', "Confirmar e trocar a chave")
g.page("payment", "Pagamento", "Para onde vai o dinheiro da loja. É a tela mais sensível do painel.", "Ação principal: salvar. Trocar a chave Pix pede a senha.", [
    state("pagamento", "Pix, dinheiro e cartão", "Abriu a tela", pays()),
    state("senha", "Confirmar a senha", "Salvou com outra chave Pix", pays(extra=ask()), "Diálogo (T6), antes de mudar o destino do dinheiro."),
    state("senha-errada", "Senha errada", "A senha não confere", pays(extra=ask("A senha não confere. Tente de novo.")), "Erro no campo (T1). A chave antiga continua valendo."),
    state("trocada", "Chave trocada", "Confirmou a senha", pays(notice=callout("success", "Chave Pix trocada", "Vale para os próximos pedidos. Faça um pedido de teste e confira se o nome que aparece no banco é o seu.")), "Aviso fixo (T4), porque pede uma conferência."),
    state("cpf", "Chave com dado pessoal", "Usou CPF, celular ou e-mail", pays(pix_id="123.456.789-09", hint="", warn=callout("warning", "Todo cliente vai ver este CPF", "Crie uma chave aleatória no aplicativo do banco e use aqui.")), "Avisa (T4), mas deixa salvar."),
    state("erros", "Campos com erro", "Salvou com dados faltando", pays(errs=True), "Erro em cada campo (T1). O limite de letras vem do próprio Pix."),
    state("nenhuma", "Nenhuma forma", "Desligou todas", pays(pix=False, methods=False, notice=callout("error", "Escolha pelo menos uma forma", "Sem forma de pagamento, ninguém consegue pedir.")), "Impede salvar (T4)."),
])

# Conta
def acct(notice="", extra="", res=""):
    return cfg("Conta e dados", two(box("Sua conta", f'<p class="addr">{ico("user-round")}<span>Beatriz Dias<br>beatriz@brasa27.example</span></p><div class="brow">{btn("Trocar senha", "outline")}{btn(ico("log-out") + "Sair", "outline", """data-goto="access/tela/entrar" """)}</div>') + box("Exportar dados", btn(ico("download") + "Exportar tudo", "secondary", 'data-state-to="exportando"'), "Loja, cardápio e pedidos em um arquivo. Ele tem dados dos clientes: guarde com cuidado."),
        box("Dados de um cliente", f'<div class="srch">{field("Celular do cliente", "(16) 99123-4567")}{btn("Buscar", "secondary", """data-state-to="cliente" """)}</div>{res}', "Use quando um cliente pedir para apagar os dados dele.") + box("Excluir a loja e a conta", btn("Excluir tudo", "danger-text", 'data-state-to="excluir"'), "Apaga a loja, o cardápio e os pedidos. Não dá para desfazer.")), "", two=True, notice=notice, extra=extra)
found = f'<div class="found"><p><b>3 pedidos</b> com este celular. O último foi em 29 de dezembro.</p>{btn("Apagar dados deste cliente", "danger-text", """data-state-to="apagar" """)}</div>'
g.page("account", "Conta e dados", "O que a lei garante ao cliente e à loja: exportar e apagar.", "Ação principal: encontrar e apagar os dados de um cliente. A exclusão da conta fica por último.", [
    state("conta", "Conta", "Abriu a tela", acct()),
    state("exportando", "Preparando o arquivo", "Tocou em Exportar tudo", acct(callout("info", "Estamos preparando o arquivo", "Pode levar alguns minutos. O download começa nesta página.")), "Aviso fixo (T4)."),
    state("cliente", "Cliente encontrado", "Buscou um celular", acct(res=found)),
    state("nao-achou", "Cliente não encontrado", "Nenhum pedido com o celular", acct(res='<p class="quiet">Nenhum pedido com este celular. Confira o DDD e o número.</p>')),
    state("apagar", "Apagar dados do cliente", "Tocou em Apagar", acct(res=found, extra=csheet("Apagar os dados deste cliente?", "<p>Nome, celular e endereço saem dos 3 pedidos. Os valores continuam no seu histórico. Não dá para desfazer.</p>", "Apagar dados", True)), "Pede confirmação (T6)."),
    state("em-aberto", "Pedido em andamento", "O cliente tem um pedido em aberto", acct(res=callout("warning", "Este cliente tem 1 pedido em andamento", "Conclua ou cancele o pedido 148 antes de apagar os dados.")), "Aviso fixo (T4)."),
    state("excluir", "Excluir a loja", "Tocou em Excluir tudo", acct(extra=csheet("Excluir a Brasa 27?", f'<p>Isto apaga a loja, 5 produtos e 143 pedidos, e o link para de funcionar. Exporte os dados antes, se precisar.</p>{field("Digite Brasa 27 para confirmar", "Brasa 27")}{pwd("Sua senha", "12345678")}', "Excluir para sempre", True)), "Pede o nome da loja e a senha (T6), por ser a ação mais grave."),
    state("bloqueada", "Exclusão bloqueada", "A loja tem pedidos em aberto", acct(extra=dialog("Termine os 5 pedidos antes", "Há pedidos em andamento. Conclua ou cancele cada um para poder excluir a loja.", "Voltar", "Ver pedidos")), "Diálogo (T6)."),
])
if __name__ == "__main__":
    print(g.SEEN, sum(g.SEEN.values()))
