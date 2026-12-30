from pathlib import Path

PAGES = Path(__file__).parent / "pages"

def ico(n): return f'<i data-icon="{n}"></i>'
def ph(k, label, cls=""): return f'<span class="ph ph-{k} {cls}" role="img" aria-label="{label}"></span>'
def btn(t, cls="", attrs=""): return f'<button class="btn {cls}" {attrs}>{t}</button>'
def callout(kind, title, text, action=""):
    icon = {"warning": "circle-alert", "error": "circle-alert", "info": "info", "success": "circle-check"}[kind]
    return f'<div class="callout {kind}" role="status">{ico(icon)}<div class="body"><strong>{title}</strong>{text}{action}</div></div>'
def snack(text, action="Desfazer"): return f'<div class="snackbar-host"><div class="snackbar" role="status"><span class="msg">{text}</span>{btn(action, "text") if action else ""}</div></div>'
def dialog(title, text, stay, go):
    return (f'<div class="overlay" data-overlay data-static><div class="dialog" role="alertdialog" aria-label="{title}"><h2>{title}</h2><p>{text}</p>'
            f'<div class="actions">{btn(stay, "text")}{btn(go)}</div></div></div>')
def stepper(n, what): return f'<span class="stepper"><button aria-label="Diminuir {what}">{ico("minus")}</button><b class="num">{n}</b><button aria-label="Aumentar {what}">{ico("plus")}</button></span>'

GROUP, THEME = "Site da loja", 'data-theme-panel="light"'
SEEN = {}
serial = 0
def state(sid, label, when, html, note="", look=""):
    global serial
    serial += 1
    html = html.replace(' name="', f' name="s{serial}-')
    return (f'<div class="v-state" {THEME} data-state="{sid}" data-label="{label}" data-trigger="{when}"'
            + (f' data-note="{note}"' if note else "") + (f' data-look="{look}"' if look else "") + f'>{html}</div>')
def page(pid, title, lead, purpose, states):
    SEEN[title] = len(states)
    (PAGES / f"{pid}.html").write_text(
        (f'<section class="v-page" data-page="{pid}" data-title="{title}" data-group="{GROUP}"><h1>{title}</h1><p class="v-lead">{lead}</p>'
        f'<article class="v-screen" data-screen="tela" data-title="{len(states)} situações" data-purpose="{purpose}">{"".join(states)}</article></section>\n').replace("R$ ", "R$\u00a0"))

STORES = {
    "burger": dict(name="Brasa 27", mono="B2", line="Hambúrguer na brasa", cover="duplo", hours="Aberto até 23h", cats=["Lanches", "Combos", "Acompanhamentos", "Bebidas"], items=[
        ("Duplo bacon", "Duas carnes, cheddar, bacon crocante e cebola roxa", "R$ 36,90", "bacon"),
        ("Brasa clássico", "Carne de 160 g, queijo prato, alface, tomate e molho da casa", "R$ 28,90", "classico"),
        ("Combo brasa com fritas", "Brasa clássico com porção individual de fritas", "R$ 42,90", "combo"),
        ("Fritas da casa", "Com queijo ralado e salsinha", "R$ 18,90", "fritas"),
        ("Limonada", "Copo de 400 ml, feita na hora", "R$ 9,90", None)]),
    "marmita": dict(name="Marmita da Lu", mono="ML", line="Comida caseira no almoço", cover="marmita", hours="Aberto até 15h", cats=["Hoje", "Saladas", "Bebidas"], items=[
        ("Tigela da casa", "Arroz, ovo, legumes e carne refogada", "R$ 24,00", "marmita"),
        ("Frango com salada", "Frango grelhado, ovo, milho e repolho roxo", "R$ 26,00", "frango"),
        ("Suco de laranja", "Copo de 300 ml", "R$ 8,00", None)]),
    "acai": dict(name="Roxo Gelado", mono="RG", line="Açaí e sorvetes", cover="acai", hours="Aberto até 22h", cats=["Copos", "Shakes", "Bebidas"], items=[
        ("Açaí no copo", "Escolha o tamanho e até 6 acompanhamentos", "A partir de R$ 16,00", "acai"),
        ("Shake de chocolate", "Com biscoito e calda", "R$ 19,00", "shake"),
        ("Água", "Garrafa de 500 ml", "R$ 4,00", None)]),
    "pizza": dict(name="Forno da Vila", mono="FV", line="Pizza de forno a lenha", cover="pizza", hours="Aberto até 0h", cats=["Pizzas", "Bebidas"], items=[
        ("Marguerita", "Molho de tomate, muçarela e manjericão", "A partir de R$ 42,00", "pizza"),
        ("Frango com cebola roxa", "Frango desfiado, queijo e coentro", "A partir de R$ 46,00", "pizza2"),
        ("Refrigerante", "Lata de 350 ml", "R$ 7,00", None)]),
}
def app(key, html, cls=""): return f'<div class="app store s-{key} {cls}">{html}</div>'
def bar(title, back, key=None): return f'<header class="topbar"><button class="icon-btn" aria-label="Voltar" data-goto="{back}">{ico("arrow-left")}</button><span class="title">{title}</span></header>'

# Página da loja
def storefront(key, cart=False, featured=True, photos=True, notice="", closed="", sold=(), items=None, cats=None, broken=False, name=None, body=None):
    s = STORES[key]
    items = items or s["items"]
    cats = cats or s["cats"]
    status = f'<li class="shut">{ico("clock")}{closed}</li>' if closed else f'<li class="open">{ico("clock")}{s["hours"]}</li>'
    cover = ph(s["cover"], "Foto de capa", "cover") if photos else '<span class="cover plain"></span>'
    head = (f'{cover}<header class="sheet-head"><span class="logo">{s["mono"]}</span><h1>{name or s["name"]}</h1><p>{s["line"]}</p>'
            f'<ul class="facts">{status}<li>{ico("bike")}Entrega R$ 5,00</li><li>{ico("shopping-bag")}Mínimo R$ 20,00</li></ul>{notice}</header>')
    def pic(it):
        if not photos: return ""
        if broken and it is items[1]: return f'<span class="ph none" role="img" aria-label="Foto indisponível">{ico("image-off")}</span>'
        return ph(it[3], it[0]) if it[3] else f'<span class="ph none">{ico("utensils")}</span>'
    def card(it, big=False):
        out = it[0] in sold
        side = '<span class="tag">Esgotado</span>' if out else f'<button class="add" aria-label="Escolher {it[0]}" data-goto="product/tela/simples">{ico("plus")}</button>'
        big = big and not out
        return (f'<article class="{"hero-item" if big else "item"} {"out" if out else ""}">{pic(it)}<div><h3>{it[0]}</h3><p class="clamp-2">{it[1]}</p>'
                f'<b class="price">{it[2]}</b></div>{side}</article>')
    menu = body or f'<h2>{cats[0]}</h2><div class="products">{"".join(card(it, featured and photos and i == 0) for i, it in enumerate(items))}</div>'
    nav = "" if body else '<nav class="cats" aria-label="Categorias">' + "".join(f'<button class="chip" aria-pressed="{"true" if i == 0 else "false"}">{c}</button>' for i, c in enumerate(cats)) + "</nav>"
    foot = f'<div class="cart"><button class="btn block" data-goto="cart/tela/com-itens"><span class="q num">2</span><span>Ver carrinho</span><b class="num">R$ 59,80</b></button></div>' if cart else ""
    return app(key, f'{head}{nav}<main class="menu">{menu}<p class="by"><a href="#store/tela/aberta">Feito com MenuLabs, de código aberto</a></p></main>{foot}', "" if photos else "plainstore")
def full(key, icon, title, text, action):
    return app(key, f'<div class="screen-error"><span class="big">{ico(icon)}</span><h2>{title}</h2><p>{text}</p>{action}</div>')

long_items = [("Hambúrguer artesanal de costela com queijo coalho, geleia de pimenta e cebola caramelizada", "Carne de costela de 200 g, queijo coalho grelhado, geleia de pimenta feita na casa, cebola caramelizada e pão de batata", "R$ 1.248,90", "bacon")] + STORES["burger"]["items"][1:]
page("store", "Página da loja", "A pessoa chega por um link do WhatsApp e quer saber o que tem e quanto custa.", "Ação principal: escolher um produto. A foto vende, o preço decide.", [
    state("aberta", "Aberta", "A loja está no horário", storefront("burger"), "O primeiro produto é grande porque a loja o destacou."),
    state("com-carrinho", "Com itens no carrinho", "Há itens escolhidos", storefront("burger", cart=True)),
    state("sem-destaque", "Sem produto em destaque", "A loja não destacou nenhum produto", storefront("pizza", featured=False), "Cor clara: o texto do botão vira preto."),
    state("sem-fotos", "Sem nenhuma foto", "Loja nova", storefront("marmita", photos=False), "Sem capa, o topo usa a cor da loja."),
    state("esgotado", "Produto esgotado", "A loja marcou o item como esgotado", storefront("acai", sold=("Açaí no copo",)), "O destaque esgotado volta ao tamanho comum."),
    state("fechada", "Fechada", "Fora do horário", storefront("burger", cart=True, closed="Fechado", notice=callout("info", "Abre hoje às 18h", "Você já pode montar o pedido e enviar quando a loja abrir.")), "Aviso fixo (T4)."),
    state("pausada", "Pausada", "A loja pausou os pedidos", storefront("acai", closed="Pausado", notice=callout("warning", "A loja pausou os pedidos", "Você pode montar o pedido. O envio volta quando a loja retomar.")), "Aviso fixo (T4)."),
    state("vazio", "Cardápio ainda vazio", "Loja criada sem produtos", storefront("marmita", photos=False, body=f'<div class="empty"><span class="big">{ico("utensils")}</span><h2>O cardápio está chegando</h2><p>A loja ainda está cadastrando os produtos. Volte em breve.</p></div>')),
    state("longo", "Nomes longos", "Textos e preços no limite", storefront("burger", cart=True, name="Hamburgueria e Lanchonete Brasa Vinte e Sete do Jardim América", items=long_items, cats=["Lanches especiais da casa", "Acompanhamentos", "Combos para a família", "Bebidas"]), "O nome quebra em linhas; as categorias rolam de lado."),
    state("foto-quebrada", "Foto que não carregou", "Falha ao baixar uma imagem", storefront("burger", featured=False, broken=True), "O espaço continua igual, sem ícone de imagem quebrada."),
    state("nao-encontrada", "Loja não encontrada", "O endereço não existe", app("none", f'<div class="screen-error"><span class="big">{ico("store")}</span><h2>Não achamos esta loja</h2><p>Confira o link com quem o enviou. Ele pode ter mudado.</p></div>'), "Tela inteira (T5). Usa a cor neutra, porque não há loja."),
    state("erro", "Erro ao abrir", "O servidor não respondeu", full("none", "cloud-off", "Não conseguimos abrir o cardápio", "A falha é nossa, não do seu celular. Tente de novo em instantes.", btn("Tentar de novo", attrs='data-state-to="aberta"')), "Tela inteira (T5)."),
])

# Montagem
def opt(name, price, kind="check", on=False, out=False, qty=None, gid="g", off=False):
    if out: return f'<div class="opt out"><span>{name}</span><span class="tag">Esgotado</span></div>'
    p = f'<small class="num">{price}</small>'
    if qty is not None:
        c = stepper(qty, name) if qty else f'<button class="add small" aria-label="Adicionar {name}">{ico("plus")}</button>'
        return f'<div class="opt {"on" if qty else ""}"><span>{name}{p}</span>{c}</div>'
    t = "radio" if kind == "radio" else "checkbox"
    return f'<label class="opt {"on" if on else ""} {"off" if off else ""}"><span>{name}{p}</span><input type="{t}" name="{gid}" {"checked" if on else ""} {"disabled" if off else ""}></label>'
def group(name, rule, opts, count="", need=False, error="", gid=""):
    req = '<span class="tag need">Obrigatório</span>' if need else (f'<span class="tag">{count}</span>' if count else "")
    err = f'<p class="gerr">{ico("circle-alert")}{error}</p>' if error else ""
    return f'<fieldset class="group {"bad" if error else ""}" {f"id={gid}" if gid else ""}><legend><strong>{name}</strong><small>{rule}</small></legend>{req}{err}<div class="opts">{"".join(opts)}</div></fieldset>'
def note(v=""): return f'<div class="field"><label>Alguma observação?<textarea rows="2" maxlength="200" placeholder="Ex.: sem cebola">{v}</textarea></label><div class="help"><span class="count">{len(v)}/200</span></div></div>'
def product(key, name, desc, pic, groups, total, allergens="", qty=1, notice="", cta="Adicionar", disabled=False, art=""):
    al = f'<p class="al">{ico("info")}{allergens}</p>' if allergens else ""
    visual = art or ph(pic, name)
    return app(key, f'{bar(STORES[key]["name"], "store/tela/aberta")}<div class="build"><div class="visual">{visual}</div><main class="form">{notice}<h1>{name}</h1><p>{desc}</p>{al}{groups}{note()}</main></div>'
               f'<div class="cart two">{stepper(qty, "quantidade")}<button class="btn" {"disabled" if disabled else ""} data-goto="cart/tela/com-itens"><span>{cta}</span><b class="num">{total}</b></button></div>', "building")
CUP = "M52 70H188L172 222Q171 232 161 232H79Q69 232 68 222Z"
def cup(level=0):
    t = ""
    if level: t = ('<g class="o-banana"><ellipse cx="82" cy="70" rx="17" ry="10"/><ellipse cx="116" cy="62" rx="17" ry="10"/><ellipse cx="152" cy="68" rx="17" ry="10"/></g>'
                   '<g class="o-morango"><path d="M92 40q14-10 22 4-6 16-14 20-12-8-8-24Z"/><path d="M136 36q15-8 21 6-8 16-16 18-10-9-5-24Z"/></g>'
                   '<g class="o-granola">' + "".join(f'<rect x="{x}" y="{y}" width="9" height="7" rx="3"/>' for x, y in [(66, 58), (100, 76), (132, 76), (168, 58), (118, 44), (76, 48), (160, 48), (146, 80)]) + '</g>'
                   '<path class="o-creme" d="M70 66C86 50 98 82 114 60S146 80 170 54" fill="none"/>')
    return (f'<svg class="cup" viewBox="0 0 240 244" role="img" aria-label="Copo de açaí{" com granola, banana, morango e creme de avelã" if level else ", ainda sem acompanhamentos"}">'
            f'<path class="o-copo" d="{CUP}"/><path class="o-acai" d="M54 80Q88 70 120 80T186 80L171 222Q170 228 161 228H79Q70 228 69 222Z"/>{t}<path class="o-borda" d="M48 70H192" fill="none"/></svg>')
size = lambda on: group("Tamanho", "Escolha 1", [opt("300 ml", "R$ 16,00", "radio", on == 0, gid="t"), opt("500 ml", "R$ 20,00", "radio", on == 1, gid="t"), opt("700 ml", "R$ 26,00", "radio", on == 2, gid="t")], need=on is None)
def tops(sel): return group("Acompanhamentos", "Até 6. Os 3 mais caros são por nossa conta.", [
    opt(n, p, on=n in sel) for n, p in [("Granola", "+ R$ 2,00"), ("Banana", "+ R$ 2,00"), ("Morango", "+ R$ 3,00"), ("Creme de avelã", "+ R$ 5,00"), ("Leite em pó", "+ R$ 2,00")]], f"{len(sel)} de 6")
ACAI = ("acai", "Açaí no copo", "Açaí batido na hora. Monte do seu jeito.", "acai")
point = lambda on=True, error="": group("Ponto da carne", "Escolha 1", [opt("Ao ponto", "", "radio", on, gid="p"), opt("Bem passada", "", "radio", gid="p")], need=True, error=error, gid="ponto" if error else "")
def extras(sel, limit=False, out=()): return group("Adicionais", "Até 2", [opt(n, p, on=n in sel, out=n in out, off=limit and n not in sel) for n, p in [("Queijo cheddar", "+ R$ 4,00"), ("Bacon extra", "+ R$ 5,00"), ("Ovo", "+ R$ 3,00"), ("Cebola caramelizada", "+ R$ 3,00")]], f"{len(sel)} de 2", gid="extras")
def sauces(a, b): return group("Molhos", "Até 3. O mais caro é por nossa conta.", [opt("Molho da casa", "+ R$ 2,00", qty=a), opt("Barbecue", "+ R$ 2,00", qty=b), opt("Picante", "+ R$ 2,50", qty=0)], f"{a + b} de 3", gid="molhos")
BAC = ("burger", "Duplo bacon", "Duas carnes, cheddar, bacon crocante e cebola roxa.", "bacon")
AL = "Contém glúten, leite e ovo."
page("product", "Montagem do produto", "A mesma escolha em dois jeitos: animada, quando a loja usa um desenho pronto, ou simples, para qualquer produto.", "Ação principal: adicionar ao pedido. O preço muda a cada escolha.", [
    state("simples", "Simples, com grupos", "Produto sem desenho, ou loja com a animação desligada", product(*BAC, point() + extras(["Queijo cheddar"]) + sauces(1, 0), "R$ 40,90", AL)),
    state("animada", "Animada, no início", "Loja com a animação ligada", product(*ACAI, size(1) + tops([]), "R$ 20,00", "Pode conter leite e castanhas.", art=cup())),
    state("animada-meio", "Animada, em andamento", "4 acompanhamentos escolhidos", product(*ACAI, size(1) + tops(["Granola", "Banana", "Morango", "Creme de avelã"]), "R$ 22,00", "Pode conter leite e castanhas.", art=cup(1)), "Cada escolha cai no copo em menos de meio segundo. Com movimento reduzido, aparece direto."),
    state("sem-opcoes", "Sem opções", "Produto que não tem nada para escolher", product("burger", "Fritas da casa", "Com queijo ralado e salsinha.", "fritas", "", "R$ 18,90", "Contém leite.")),
    state("inclusos", "Inclusos e cobrados", "Passou da quantidade inclusa", product(*BAC, point() + extras([]) + sauces(1, 1), "R$ 38,90", AL), "Os dois custam R$ 2,00: um sai de graça e o outro é cobrado.", "#molhos"),
    state("repetida", "Opção repetida", "O grupo aceita a mesma opção mais de uma vez", product(*BAC, point() + extras([]) + sauces(3, 0), "R$ 40,90", AL), "Três porções iguais: uma inclusa e duas cobradas.", "#molhos"),
    state("limite", "Limite atingido", "Já escolheu o máximo do grupo", product(*BAC, point() + extras(["Queijo cheddar", "Bacon extra"], limit=True) + sauces(0, 0), "R$ 45,90", AL), "As outras opções ficam desligadas, e o contador mostra 2 de 2.", "#extras"),
    state("falta", "Falta escolher", "Tocou em Adicionar sem uma escolha obrigatória", product(*BAC, point(False, "Escolha o ponto da carne para continuar.") + extras([]) + sauces(0, 0), "R$ 36,90", AL), "Erro no campo (T1). O botão nunca fica desligado: ele leva até o que falta.", "#ponto"),
    state("opcao-esgotada", "Opção esgotada", "A loja marcou a opção como esgotada", product(*BAC, point() + extras([], out=("Ovo",)) + sauces(0, 0), "R$ 36,90", AL), look="#extras"),
    state("esgotou", "Esgotou durante a montagem", "O produto acabou enquanto a pessoa escolhia", product(*BAC, point() + extras(["Queijo cheddar"]), "R$ 40,90", AL, notice=callout("error", "O Duplo bacon acabou agora", "Escolha outro produto do cardápio.", btn("Ver cardápio", "text", 'data-goto="store/tela/aberta"')), disabled=True), "Aviso fixo (T4).", ".callout"),
    state("longo", "Muitas opções", "Nomes e listas no limite", product("pizza", "Pizza grande de frango desfiado com requeijão cremoso, milho e azeitonas pretas", "Massa de fermentação lenta, molho de tomate da casa e borda alta.", "pizza2", group("Tamanho", "Escolha 1", [opt("Média, 6 fatias", "R$ 46,00", "radio", gid="z"), opt("Grande, 8 fatias", "R$ 58,00", "radio", True, gid="z"), opt("Família, 12 fatias, serve até cinco pessoas", "R$ 84,00", "radio", gid="z")]) + group("Borda", "Até 1", [opt(n, p, "radio", gid="b") for n, p in [("Sem recheio", "Grátis"), ("Requeijão cremoso com um toque de alho assado", "+ R$ 9,00"), ("Cheddar", "+ R$ 9,00"), ("Chocolate ao leite", "+ R$ 11,00")]]), "R$ 58,00", "Contém glúten e leite. Feito em cozinha que usa ovo, castanhas e soja.")),
    state("edicao", "Edição de um item", "Tocou em Editar no carrinho", product(*BAC, point() + extras(["Queijo cheddar"]) + sauces(1, 0), "R$ 40,90", AL, cta="Salvar"), "Volta para o carrinho com a escolha trocada."),
])

# Carrinho
def line(name, opts, qty, price, pic=None, flag="", bad=False):
    p = ph(pic, name) if pic else f'<span class="ph none">{ico("utensils")}</span>'
    ctl = "" if bad else stepper(qty, name)
    o = f'<p>{opts}</p>' if opts else ""
    return (f'<article class="line {"bad" if bad else ""}">{p}<div><h3>{name}</h3>{o}{flag}<div class="lr"><b class="price">{price}</b>{ctl}</div></div>'
            f'<div class="acts">{"" if bad else f"""<button class="icon-btn" aria-label="Editar {name}" data-goto="product/tela/edicao">{ico("pencil")}</button>"""}<button class="icon-btn" aria-label="Remover {name}" data-state-to="removido">{ico("trash-2")}</button></div></article>')
def total(rows, last):
    return '<dl class="sum">' + "".join(f'<div><dt>{a}</dt><dd class="num">{b}</dd></div>' for a, b in rows) + f'<div class="tot"><dt>Total</dt><dd class="num">{last}</dd></div></dl>'
def cart(key, lines, rows, last, notice="", cta="Continuar", disabled=False, extra=""):
    b = btn(f"<span>{cta}</span><b class='num'>{last}</b>", "block", f'{"disabled" if disabled else ""} data-goto="checkout/tela/entrega"')
    return app(key, f'{bar("Seu pedido", "store/tela/com-carrinho")}<div class="cols"><main>{notice}{"".join(lines)}{btn(ico("plus") + "Adicionar mais itens", "text", """data-goto="store/tela/com-carrinho" """)}</main><aside>{total(rows, last)}<div class="deskbtn">{b}</div></aside></div>{extra}<div class="cart phonebtn">{b}</div>')
L1 = line("Duplo bacon", "Ao ponto, queijo cheddar, molho da casa", 1, "R$ 40,90", "bacon")
L2 = line("Fritas da casa", "", 1, "R$ 18,90", "fritas")
R = [("Subtotal", "R$ 59,80"), ("Entrega", "R$ 5,00")]
page("cart", "Carrinho", "A pessoa confere o que escolheu e quanto vai pagar.", "Ação principal: continuar para o envio. O carrinho fica guardado neste aparelho.", [
    state("com-itens", "Com itens", "Dois produtos escolhidos", cart("burger", [L1, L2], R, "R$ 64,80")),
    state("vazio", "Vazio", "Nada escolhido ainda", app("marmita", bar("Seu pedido", "store/tela/aberta") + f'<div class="empty"><span class="big">{ico("shopping-bag")}</span><h2>Seu pedido começa no cardápio</h2><p>Escolha um produto e ele aparece aqui.</p>{btn("Ver cardápio", attrs="""data-goto="store/tela/aberta" """)}</div>')),
    state("um-item", "Um item só", "Um produto escolhido", cart("pizza", [line("Marguerita", "Média, 6 fatias, sem recheio na borda", 1, "R$ 42,00", "pizza")], [("Subtotal", "R$ 42,00"), ("Entrega", "R$ 5,00")], "R$ 47,00")),
    state("minimo", "Abaixo do mínimo", "Subtotal menor que o mínimo da entrega", cart("marmita", [line("Suco de laranja", "", 2, "R$ 16,00")], [("Subtotal", "R$ 16,00"), ("Entrega", "R$ 5,00")], "R$ 21,00", callout("info", "Faltam R$ 4,00 para a entrega", "O mínimo é R$ 20,00 em produtos. Para retirar na loja, não há mínimo.")), "Aviso fixo (T4). Pode continuar, porque a retirada não tem mínimo."),
    state("removido", "Item removido", "Tocou na lixeira", cart("burger", [L1], [("Subtotal", "R$ 40,90"), ("Entrega", "R$ 5,00")], "R$ 45,90", extra=snack("Fritas da casa saiu do pedido")), "Aviso rápido (T3) com Desfazer, sem pedir confirmação antes."),
    state("esgotou", "Item esgotou", "Um produto acabou depois de escolhido", cart("burger", [L1, line("Fritas da casa", "", 1, "R$ 18,90", "fritas", f'<p class="flag">{ico("circle-alert")}Acabou agora</p>', True)], [("Subtotal", "R$ 40,90"), ("Entrega", "R$ 5,00")], "R$ 45,90", callout("warning", "Um item acabou", "Fritas da casa saiu do total e não vai no pedido.")), "Aviso fixo (T4) e marca no próprio item."),
    state("preco", "Preço mudou", "A loja mudou o preço depois da escolha", cart("burger", [line("Duplo bacon", "Ao ponto, queijo cheddar, molho da casa", 1, "R$ 42,90", "bacon", f'<p class="flag">{ico("info")}Antes: R$ 40,90</p>'), L2], [("Subtotal", "R$ 61,80"), ("Entrega", "R$ 5,00")], "R$ 66,80", callout("warning", "Um preço mudou", "O Duplo bacon subiu R$ 2,00. O total já está atualizado.")), "Aviso fixo (T4)."),
    state("fechou", "Loja fechou", "O horário acabou com o carrinho aberto", cart("burger", [L1, L2], R, "R$ 64,80", callout("info", "A loja fechou", "Abre amanhã às 18h. Seu pedido fica guardado neste aparelho."), "Envio quando abrir", True), "Aviso fixo (T4). O botão diz por que está desligado."),
    state("longo", "Muitos itens", "Nomes, quantidades e valores no limite", cart("burger", [line("Hambúrguer artesanal de costela com queijo coalho, geleia de pimenta e cebola caramelizada", "Bem passada, queijo cheddar, bacon extra, 2 molho da casa, barbecue. Observação: cortar ao meio e mandar o molho separado", 50, "R$ 62.445,00", "bacon"), L1, L2, line("Limonada", "", 12, "R$ 118,80"), line("Brasa clássico", "Ao ponto", 3, "R$ 86,70", "classico")], [("Subtotal", "R$ 62.710,30"), ("Entrega", "R$ 5,00")], "R$ 62.715,30")),
])

# Checkout
def field(label, value="", hint="", err="", fid="", kind="text", cls=""):
    msg = f'<div class="help">{ico("circle-alert")}{err}</div>' if err else (f'<div class="help">{hint}</div>' if hint else "")
    return f'<div class="field {"is-error" if err else ""} {cls}" {f"id={fid}" if fid else ""}><label>{label}<span class="control"><input type="{kind}" value="{value}" {"aria-invalid=true" if err else ""}></span></label>{msg}</div>'
def pay(sel, change=""):
    o = [("pix", "qr-code", "Pix", "Pague pelo código na próxima tela"), ("cash", "banknote", "Dinheiro", "Pague ao receber"), ("card", "credit-card", "Cartão", "Débito ou crédito, na maquininha da loja")]
    return '<section class="box pays"><h2>Pagamento</h2>' + "".join(f'<label class="opt pay {"on" if k == sel else ""}">{ico(i)}<span>{t}<small>{d}</small></span><input type="radio" name="pay" {"checked" if k == sel else ""}></label>' for k, i, t, d in o) + change + '</section>'
def checkout(mode="delivery", payment="pix", who=("Marina Souza", "(16) 99123-4567"), remember=False, notice="", errs=False, hood="Jardim América", change="", sending=False, extra="", saved=False, hood_err=""):
    seg = f'<div class="segmented wide"><button aria-pressed="{"true" if mode == "delivery" else "false"}" data-state-to="entrega">{ico("bike")}Entrega</button><button aria-pressed="{"true" if mode == "pickup" else "false"}" data-state-to="retirada">{ico("store")}Retirada</button></div>'
    n, p = ("", "(16) 9912") if errs else who
    me = (f'<section class="box"><h2>Seus dados</h2>{callout("info", "Dados lembrados neste aparelho", "Confira se continuam certos.", btn("Apagar deste aparelho", "text")) if saved else ""}'
          f'{field("Nome", n, err="Informe seu nome." if errs else "", fid="nome" if errs else "")}{field("Celular", p, "A loja usa este número para falar do pedido.", "Informe o DDD e os 9 números." if errs else "", "celular" if errs else "", "tel")}'
          f'<label class="check"><input type="checkbox" {"checked" if remember else ""}>Lembrar meus dados neste aparelho</label></section>')
    if mode == "delivery":
        where = (f'<section class="box" id="onde"><h2>Endereço</h2><div class="field {"is-error" if hood_err else ""}"><label>Bairro<span class="control"><select><option>{hood}</option></select>{ico("chevron-down")}</span></label>'
                 f'<div class="help">{ico("circle-alert") + hood_err if hood_err else "Entrega neste bairro: R$ 5,00"}</div></div>'
                 f'<div class="two-f">{field("Rua", "" if errs else "Rua das Acácias", err="Informe a rua." if errs else "", fid="rua" if errs else "")}{field("Número", "" if errs else "120", err="Informe o número, ou s/n." if errs else "", fid="numero" if errs else "")}</div>'
                 f'{field("Complemento (opcional)", "" if errs else "Apto 32")}{field("Ponto de referência (opcional)")}</section>')
        rows, last = R, "R$ 64,80"
    else:
        where = f'<section class="box" id="onde"><h2>Retirar em</h2><p class="addr">{ico("map-pin")}<span>Av. Central, 450, Centro<br>Brasa 27, aberto até 23h</span></p></section>'
        rows, last = [("Subtotal", "R$ 59,80"), ("Retirada", "Grátis")], "R$ 59,80"
    b = btn(f"<span>Enviar pedido</span><b class='num'>{last}</b>", "block" + (" is-loading" if sending else ""), 'data-goto="tracking/tela/pix"' + (' aria-busy="true"' if sending else ""))
    items = '<ul class="mini-items"><li><span>1 Duplo bacon</span><b class="num">R$ 40,90</b></li><li><span>1 Fritas da casa</span><b class="num">R$ 18,90</b></li></ul>'
    return app("burger", f'{bar("Finalizar pedido", "cart/tela/com-itens")}<div class="cols {"busy" if sending else ""}"><main>{notice}{seg}{where}{me}{pay(payment, change)}</main><aside><section class="box"><h2>Resumo</h2>{items}{total(rows, last)}</section><div class="deskbtn">{b}</div></aside></div>{extra}<div class="cart phonebtn">{b}</div>')
troco = f'<div class="change">{field("Troco para quanto? (opcional)", "R$ 100,00", "Seu troco será R$ 35,20.")}</div>'
errsum = '<div class="callout error form-summary" role="alert">' + ico("circle-alert") + '<div class="body"><strong>Corrija 4 campos para enviar</strong><ul><li><a href="#checkout/tela/erros">Rua</a></li><li><a href="#checkout/tela/erros">Número</a></li><li><a href="#checkout/tela/erros">Nome</a></li><li><a href="#checkout/tela/erros">Celular</a></li></ul></div></div>'
page("checkout", "Checkout", "Uma página só, sem criar conta: como receber, quem é e como pagar.", "Ação principal: enviar o pedido. O total fica sempre à vista.", [
    state("entrega", "Entrega", "Escolheu receber em casa", checkout()),
    state("retirada", "Retirada", "Escolheu buscar na loja", checkout("pickup"), "Some o endereço do cliente e aparece o da loja."),
    state("pix", "Pix", "Forma de pagamento Pix", checkout(), "É a primeira opção porque a loja confirma antes do preparo.", ".pays"),
    state("dinheiro", "Dinheiro com troco", "Forma de pagamento dinheiro", checkout(payment="cash", change=troco), look=".pays"),
    state("cartao", "Cartão na entrega", "Forma de pagamento cartão", checkout(payment="card"), look=".pays"),
    state("lembrados", "Dados lembrados", "Já marcou Lembrar meus dados neste aparelho", checkout(remember=True, saved=True), "A opção começa desmarcada na primeira compra.", ".box:nth-of-type(2)"),
    state("erros", "Campos com erro", "Tocou em Enviar com campos vazios", checkout(errs=True, notice=errsum), "Erro em cada campo (T1) e resumo no topo (T2)."),
    state("bairro", "Bairro não atendido", "O bairro saiu da lista depois da escolha", checkout(hood="Vila Nova", hood_err="A loja não entrega mais neste bairro.", notice=callout("warning", "Sem entrega na Vila Nova", "Escolha outro bairro ou retire na loja.", btn("Retirar na loja", "text", 'data-state-to="retirada"'))), "Aviso fixo (T4) e erro no campo (T1)."),
    state("enviando", "Enviando", "Tocou em Enviar", checkout(sending=True), "Toques repetidos não criam outro pedido."),
    state("sem-internet", "Sem internet", "A conexão caiu ao enviar", checkout(notice=callout("error", "Você está sem internet", "Não sabemos se o pedido chegou. Tente de novo: ele não será duplicado.", btn("Tentar de novo", "text", 'data-state-to="enviando"'))), "Aviso fixo (T4). Nada do que foi digitado se perde."),
    state("total-mudou", "Total mudou", "O preço mudou antes do envio", checkout(extra=dialog("O total agora é R$ 66,80", "O Duplo bacon subiu R$ 2,00 enquanto você finalizava. Antes, o total era R$ 64,80.", "Rever pedido", "Enviar por R$ 66,80")), "Diálogo (T6): a pessoa decide antes de pagar outro valor."),
    state("fechou", "Loja fechou antes do envio", "A loja fechou ou pausou neste momento", checkout(extra=dialog("A loja acabou de fechar", "Abre amanhã às 18h. Seu pedido fica guardado neste aparelho, e você envia quando ela abrir.", "Ver cardápio", "Guardar pedido")), "Diálogo (T6)."),
    state("tentativas", "Muitas tentativas", "Enviou várias vezes em pouco tempo", checkout(notice=callout("warning", "Espere 1 minuto para enviar", "Recebemos muitas tentativas seguidas. Seus dados continuam aqui.")), "Aviso fixo (T4)."),
])

# Acompanhamento
def qr():
    n, cells = 25, ""
    seed = 7
    for y in range(n):
        for x in range(n):
            seed = (seed * 1103515245 + 12345) % 2147483648
            corner = (x < 8 and y < 8) or (x > 16 and y < 8) or (x < 8 and y > 16)
            if not corner and seed % 100 < 48: cells += f"M{x} {y}h1v1h-1z"
    for a, b in ((0, 0), (18, 0), (0, 18)): cells += f"M{a} {b}h7v7h-7zM{a+1} {b+1}v5h5v-5zM{a+2} {b+2}h3v3h-3z"
    return f'<svg class="qr" viewBox="-2 -2 29 29" role="img" aria-label="QR code do Pix, ilustrativo"><path fill-rule="evenodd" d="{cells}"/></svg>'
def steps(names, at):
    return '<ol class="steps">' + "".join(f'<li class="{"done" if i < at else "now" if i == at else ""}" {"aria-current=step" if i == at else ""}><span>{ico("check") if i < at else ""}</span>{n}</li>' for i, n in enumerate(names)) + "</ol>"
DEL = ["Recebido", "Aceito", "Em preparo", "Saiu para entrega", "Concluído"]
PIK = ["Recebido", "Aceito", "Em preparo", "Pronto", "Concluído"]
def track(title, text, at=0, names=DEL, card="", payline="Pix, a loja ainda não confirmou", icon="clock", tone="", notice="", key="burger", zap=True, extra="", pickup=False):
    s = STORES[key]
    head = f'<section class="hero-status {tone}"><span class="big">{ico(icon)}</span><h1>{title}</h1><p>{text}</p></section>'
    st = steps(names, at) if at is not None else ""
    z = btn(ico("message-circle") + "Falar com a loja no WhatsApp", "outline block") if zap else '<p class="quiet">Esta loja não informou um WhatsApp.</p>'
    dest = "Av. Central, 450, Centro" if pickup else "Entrega no endereço que você informou"
    rows = [("Subtotal", "R$ 59,80"), ("Retirada", "Grátis")] if pickup else R
    last = "R$ 59,80" if pickup else "R$ 64,80"
    det = (f'<section class="box"><h2>Pedido 148</h2><ul class="mini-items"><li><span>1 Duplo bacon<small>Ao ponto, queijo cheddar, molho da casa</small></span><b class="num">R$ 40,90</b></li><li><span>1 Fritas da casa</span><b class="num">R$ 18,90</b></li></ul>'
           f'{total(rows, last)}<p class="addr">{ico("map-pin")}<span>{"Retirar em " if pickup else ""}{dest}</span></p><p class="addr">{ico("wallet")}<span>{payline}</span></p></section>')
    return app(key, f'<header class="topbar brandbar"><span class="logo">{s["mono"]}</span><span class="title">{s["name"]}</span></header><div class="cols track"><main>{notice}{head}{card}{st}</main><aside>{det}{z}</aside></div>{extra}')
pix = (f'<section class="box pix"><h2>Pague R$ 64,80 com Pix</h2><div class="pix-in">{qr()}<div class="pix-t"><p>Copie o código e cole no aplicativo do seu banco.</p>{btn(ico("copy") + "Copiar código Pix", "block", """data-state-to="copiado" """)}'
       '<p class="quiet">O dinheiro vai direto para Brasa 27. A loja confere e confirma aqui.</p></div></div></section>')
page("tracking", "Acompanhamento", "O pedido foi enviado. A pessoa quer saber se chegou, se falta pagar e quando fica pronto.", "Ação principal: pagar o Pix ou ver em que passo o pedido está. O link pode ser repassado, então a página nunca mostra nome, celular ou endereço do cliente.", [
    state("pix", "Recebido, Pix a pagar", "Acabou de enviar com Pix", track("Falta só o Pix", "A loja já recebeu seu pedido e começa a preparar depois do pagamento.", card=pix, icon="receipt-text")),
    state("copiado", "Código copiado", "Tocou em Copiar código Pix", track("Falta só o Pix", "A loja já recebeu seu pedido e começa a preparar depois do pagamento.", card=pix, icon="receipt-text", extra=snack("Código Pix copiado", "")), "Aviso rápido (T3)."),
    state("recebido", "Recebido, dinheiro ou cartão", "Enviou com pagamento na entrega", track("Pedido recebido", "A loja vai confirmar em instantes. Esta página se atualiza sozinha.", payline="Dinheiro na entrega, troco para R$ 100,00", icon="receipt-text")),
    state("aceito", "Aceito, Pix confirmado", "A loja aceitou e conferiu o Pix", track("Seu pedido foi aceito", "O Pix foi confirmado. Já vamos começar o preparo.", 1, payline="Pix confirmado", icon="circle-check")),
    state("preparo", "Em preparo", "A loja começou o preparo", track("Estamos preparando", "Seu pedido está na cozinha.", 2, payline="Pix confirmado", icon="chef-hat")),
    state("pronto", "Pronto para retirada", "O pedido ficou pronto", track("Pode vir buscar", "Mostre o número 148 no balcão.", 3, PIK, f'<section class="box"><h2>Retirar em</h2><p class="addr">{ico("map-pin")}<span>Av. Central, 450, Centro</span></p>{btn("Abrir no mapa", "secondary block")}</section>', "Cartão na retirada", "package-check", pickup=True)),
    state("saiu", "Saiu para entrega", "O pedido está a caminho", track("Seu pedido está a caminho", "Fique de olho no portão e no celular.", 3, payline="Dinheiro na entrega, troco para R$ 100,00", icon="bike")),
    state("concluido", "Concluído", "Pedido entregue e pago", track("Pedido entregue", "Bom apetite! Obrigado por comprar com a gente.", 5, payline="Pago com Pix", icon="circle-check", card=btn("Ver cardápio", "secondary block", 'data-goto="store/tela/aberta"'))),
    state("recusado", "Recusado", "A loja não aceitou o pedido", track("A loja não pôde aceitar", "Motivo: item indisponível. Você não precisa pagar nada.", None, card=btn("Escolher outro item", "block", 'data-goto="store/tela/aberta"'), payline="Dinheiro, não cobrado", icon="circle-x", tone="stop"), "Mostra o motivo padrão, nunca o texto escrito pela loja."),
    state("cancelado", "Cancelado, com devolução", "Cancelado depois do Pix confirmado", track("Pedido cancelado", "Motivo: loja sem condições de atender agora.", None, card=callout("info", "A loja vai devolver R$ 64,80", "A devolução é feita por ela, direto para você. Quando ela confirmar, avisamos aqui."), payline="Pix confirmado, devolução pendente", icon="circle-x", tone="stop")),
    state("sem-whatsapp", "Loja sem WhatsApp", "A loja não informou o número", track("Estamos preparando", "Seu pedido está na cozinha.", 2, payline="Pix confirmado", icon="chef-hat", zap=False), look="aside"),
    state("offline", "Sem internet", "A conexão caiu com a página aberta", track("Estamos preparando", "Seu pedido está na cozinha.", 2, payline="Pix confirmado", icon="chef-hat", notice=callout("warning", "Você está sem internet", "Mostrando o status das 19h52. Atualizamos quando a conexão voltar.")), "Aviso fixo (T4), com a hora da última informação."),
    state("nao-encontrado", "Pedido não encontrado", "O código do link não existe", full("none", "search-x", "Não achamos este pedido", "Confira se o link está completo. Se precisar, fale com a loja.", ""), "Tela inteira (T5)."),
])

# Design system
def fig(html, cap, w=""): return f'<figure {f"""style="width:{w}" """ if w else ""}>{html}<figcaption>{cap}</figcaption></figure>'
def sec(title, text, figs, note="", cls=""): return f'<div class="v-section"><h2>{title}</h2><p>{text}</p><div class="v-specimen app store {cls}">{"".join(figs)}</div>' + (f'<p class="v-note">{note}</p>' if note else "") + "</div>"
MARK = '<svg class="mk" viewBox="0 0 64 64" aria-hidden="true"><g stroke-width="4" stroke-linejoin="round"><path class="m1" d="M8 10L32 26V46L20 38V56L8 51Z"/><path class="m2" d="M56 10L32 26V46L44 38V56L56 51Z"/></g></svg>'
logo = lambda c, cap: f'<figure class="lg {c}"><span>{MARK}MenuLabs</span><figcaption>{cap}</figcaption></figure>'
B = lambda extra: "".join([fig(btn("Adicionar", extra), "normal"), fig(btn("Adicionar", extra + " is-hover"), "cursor em cima"), fig(btn("Adicionar", extra + " is-focus"), "foco"), fig(btn("Adicionar", extra + " is-pressed"), "apertado"), fig(btn("Adicionar", extra + " is-loading"), "enviando"), fig(btn("Adicionar", extra, "disabled"), "desligado")])
icons = "arrow-left,plus,minus,check,pencil,trash-2,copy,clock,bike,shopping-bag,store,map-pin,wallet,qr-code,banknote,credit-card,message-circle,circle-alert,circle-check,circle-x,info,cloud-off,image-off,search-x,utensils,chef-hat,package-check,receipt-text,chevron-down"
system = f'''<section class="v-page" data-page="ds" data-title="Design system" data-group="Fundação"><h1>Design system</h1>
<p class="v-lead">Quitanda: a foto ocupa a tela e a interface fica leve em volta dela. No site, a cor principal é a da loja. No painel e no app, é o verde da MenuLabs. O amarelo marca só o que pede atenção.</p>
<div class="v-section"><h2>Logo</h2><p>As cores dependem do fundo, nunca do tema. Manga não entra no logo.</p><div class="logos">{logo("w", "Fundo branco")}{logo("g", "Verde da marca")}{logo("l", "Verde claro")}{logo("d", "Fundo escuro")}</div></div>
<div class="v-section"><h2>Cor da loja</h2><p>A loja escolhe uma cor. O texto do botão e os tons de apoio saem dela, sempre com contraste suficiente.</p><div class="v-pair">{"".join(f"""<div class="v-specimen app store s-{k}">{btn("Adicionar")}{btn("Ver detalhes", "outline")}{btn("Editar", "text")}<button class="chip" aria-pressed="true">{s["cats"][0]}</button><button class="add" aria-label="Adicionar">{ico("plus")}</button></div>""" for k, s in STORES.items())}</div></div>
<div class="v-section"><h2>Cores primárias</h2><div data-render="primitives"></div></div><div class="v-section"><h2>Papéis de cor</h2><div data-render="roles"></div></div>
<div class="v-section"><h2>Letras</h2><div class="v-card" data-render="type" data-sample="Seu pedido foi aceito. Total R$ 64,80"></div></div>
<div class="v-section"><h2>Espaços</h2><div class="v-card" data-render="space"></div></div><div class="v-section"><h2>Formas</h2><div data-render="radius"></div></div><div class="v-section"><h2>Sombras</h2><div data-render="elevation"></div></div>
<div class="v-section"><h2>Ícones</h2><div data-render="icons" data-names="{icons}"></div></div>
{sec("Botão principal", "Um por tela. O texto é um verbo.", [B("")], "Altura de 52 px. Enquanto envia, a largura não muda.")}
{sec("Botões secundários", "Para ações que não são a principal.", [fig(btn("Abrir no mapa", "secondary"), "secundário"), fig(btn("Falar com a loja", "outline"), "contorno"), fig(btn("Editar", "text"), "texto"), fig(btn("Cancelar pedido", "danger"), "perigo")])}
{sec("Campo", "O rótulo fica sempre visível. O erro diz como corrigir.", [fig(field("Nome", "Marina Souza"), "preenchido", "260px"), fig(field("Celular", "", "A loja usa este número para falar do pedido."), "vazio, com ajuda", "260px"), fig(field("Celular", "(16) 9912", err="Informe o DDD e os 9 números."), "erro (T1)", "260px")], "O erro aparece ao sair do campo e some assim que é corrigido.")}
{sec("Opção de produto", "A linha inteira é tocável.", [fig('<div class="opts">' + h + "</div>", c, "300px") for h, c in [(opt("Queijo cheddar", "+ R$ 4,00", gid="x1"), "livre"), (opt("Queijo cheddar", "+ R$ 4,00", on=True, gid="x2"), "escolhida"), (opt("Bacon extra", "+ R$ 5,00", off=True, gid="x3"), "limite atingido"), (opt("Ovo", "", out=True), "esgotada"), (opt("Molho da casa", "+ R$ 2,00", qty=2), "repetida")]], "Mínimo de 56 px de altura.")}
{sec("Quantidade, categoria e etiqueta", "Categoria rola de lado quando não cabe.", [fig(stepper(1, "item"), "quantidade"), fig('<button class="chip" aria-pressed="true">Lanches</button>', "categoria atual"), fig('<button class="chip" aria-pressed="false">Bebidas</button>', "outra categoria"), fig('<span class="tag">Esgotado</span>', "etiqueta"), fig('<span class="tag need">Obrigatório</span>', "pede atenção")])}
{sec("Item do pedido", "Usado no carrinho.", [fig(L1, "normal", "380px")])}
{sec("Avisos", "A cor sempre vem com ícone e texto.", [fig(callout(k, t, x), c, "340px") for k, t, x, c in [("info", "Abre hoje às 18h", "Você já pode montar o pedido.", "informação"), ("warning", "Um preço mudou", "O total já está atualizado.", "atenção"), ("error", "Você está sem internet", "Tente de novo.", "erro"), ("success", "Pix confirmado", "Já vamos começar o preparo.", "sucesso")]])}
<div class="v-section"><h2>Onde cada mensagem aparece</h2><p>Siga a ordem e pare na primeira que servir.</p><div class="v-card"><table class="v-table"><thead><tr><th>Pergunta</th><th>Nível</th><th>Exemplo no site</th></tr></thead><tbody>
<tr><td>A pessoa precisa decidir antes de seguir?</td><td>T6, diálogo</td><td>O total agora é R$ 66,80</td></tr><tr><td>É de um campo só?</td><td>T1, no campo. T2, resumo no topo, se houver vários</td><td>Informe o DDD e os 9 números</td></tr>
<tr><td>A tela não tem o que mostrar?</td><td>T5, tela inteira</td><td>Não achamos esta loja</td></tr><tr><td>É uma situação que dura?</td><td>T4, aviso fixo</td><td>Você está sem internet</td></tr><tr><td>É só um acontecimento rápido?</td><td>T3, aviso rápido</td><td>Fritas da casa saiu do pedido</td></tr></tbody></table></div></div>
<div class="v-section"><h2>Contraste (WCAG 2.2 AA)</h2><p>Medido a cada geração desta página.</p><div data-render="contrast"></div></div></section>'''
(PAGES / "system.html").write_text(system)
if __name__ == "__main__":
    print(SEEN, sum(SEEN.values()))
