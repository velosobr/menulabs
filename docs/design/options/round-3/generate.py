from pathlib import Path

def lum(h):
    f = lambda v: v / 12.92 if v <= .04045 else ((v + .055) / 1.055) ** 2.4
    r, g, b = [f(int(h[i:i + 2], 16) / 255) for i in (1, 3, 5)]
    return .2126 * r + .7152 * g + .0722 * b
def cr(a, b):
    x, y = sorted((lum(a), lum(b)), reverse=True)
    return (x + .05) / (y + .05)

BG = [("Fundo branco", "#ffffff", "#172019"), ("Verde da marca", "#0b7a3e", "#ffffff"), ("Verde claro", "#7bd99a", "#04301a"), ("Fundo escuro", "#0f1611", "#ecf1eb")]
P = [
    ("0", "Como estava", "Folha e manga em todos os fundos.", [("#0b7a3e", "#ffc247"), ("#ffffff", "#ffc247"), ("#04301a", "#ffc247"), ("#7bd99a", "#ffc247")]),
    ("1", "Dois verdes", "Uma página na luz e outra na sombra. O amarelo sai do logo e continua nas telas.", [("#0b7a3e", "#2ba05c"), ("#ffffff", "#a9e6bc"), ("#04301a", "#0b6b37"), ("#7bd99a", "#d5f2dd")]),
    ("2", "Folha e manga, com regra", "A manga só aparece em fundo branco e escuro, em tom mais forte no branco. No verde, entram os dois verdes.", [("#0b7a3e", "#f29a00"), ("#ffffff", "#a9e6bc"), ("#04301a", "#0b6b37"), ("#7bd99a", "#ffc247")]),
    ("3", "Folha e tomate", "Mais quente e mais comida. No verde, o tomate vira um pêssego claro.", [("#0b7a3e", "#ee5a2f"), ("#ffffff", "#ffd3c2"), ("#04301a", "#a8320f"), ("#7bd99a", "#ff9673")]),
    ("4", "Uma cor só", "Um corte no meio faz a dobra. É a versão para carimbo, nota e bordado, qualquer que seja a escolha.", [("#0b7a3e", "#0b7a3e"), ("#ffffff", "#ffffff"), ("#04301a", "#04301a"), ("#7bd99a", "#7bd99a")]),
]
def mark(a, b, gap=0):
    return (f'<svg viewBox="0 0 64 64" aria-hidden="true"><g stroke-width="4" stroke-linejoin="round">'
            f'<path transform="translate({-gap} 0)" fill="{a}" stroke="{a}" d="M8 10L32 26V46L20 38V56L8 51Z"/>'
            f'<path transform="translate({gap} 0)" fill="{b}" stroke="{b}" d="M56 10L32 26V46L44 38V56L56 51Z"/></g></svg>')
rows = ""
for k, name, why, cols in P:
    gap = 3.4 if k == "4" else 0
    cells = ""
    for (bn, bg, ink), (a, b) in zip(BG, cols):
        low = min(cr(a, bg), cr(b, bg))
        cells += f'<figure style="background:{bg};color:{ink}"><span class="lk">{mark(a, b, gap)}MenuLabs</span><figcaption>{bn}<br>Metade mais fraca: {str(round(low, 1)).replace(".", ",")}</figcaption></figure>'
    w, g = cols[0], cols[1]
    icons = (f'<div class="ic"><span class="app" style="background:#0b7a3e">{mark(*g, gap)}</span><span class="app" style="background:#fff">{mark(*w, gap)}</span>'
             f'<i style="width:32px">{mark(*w, gap)}</i><i style="width:20px">{mark(*w, gap)}</i><i style="width:16px">{mark(*w, gap)}</i></div>')
    rows += f'<section><h2>{"" if k == "0" else k + ". "}{name}</h2><p>{why}</p><div class="g">{cells}</div>{icons}</section>'
Path(__file__).with_name("logo.html").write_text(f'''<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="utf-8"><title>MenuLabs: estudo de cor do logo</title>
<meta name="claude:search" content="Estudo de cor do logo da MenuLabs, um M em forma de cardápio aberto. Compara quatro combinações de cor com a anterior sobre branco, verde da marca, verde claro e fundo escuro, com o contraste de cada uma.">
<meta name="viewport" content="width=device-width,initial-scale=1">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Gabarito:wght@700&family=Figtree:wght@400;600&display=swap">
<style>*{{box-sizing:border-box;min-width:0}}body{{margin:0;background:#f6f8f5;color:#172019;font:16px/1.5 Figtree,system-ui,sans-serif}}main{{max-width:1240px;margin:auto;padding:32px 16px 64px}}
h1,h2{{font-family:Gabarito,system-ui,sans-serif;line-height:1.15;margin:0}}h1{{font-size:36px}}h2{{font-size:24px}}p{{margin:4px 0 14px;max-width:70ch}}section{{margin-top:44px}}
.g{{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,270px),1fr));gap:12px}}figure{{margin:0;padding:40px 16px 16px;border-radius:20px;display:grid;justify-items:center;gap:26px;text-align:center}}figcaption{{font-size:14px}}
.lk{{display:flex;align-items:center;gap:10px;font:700 34px/1 Gabarito,system-ui,sans-serif}}.lk svg{{width:46px}}svg{{display:block;width:100%}}
.ic{{display:flex;align-items:center;gap:18px;margin-top:14px}}.app{{width:72px;height:72px;border-radius:18px;padding:12px}}</style></head><body><main>
<h1>Estudo de cor do logo</h1><p>O símbolo e a letra são os mesmos. O número é o contraste da metade mais fraca com o fundo; a partir de 3, ela se destaca bem. Estes fundos não mudam com o tema claro ou escuro.</p>
{rows}</main></body></html>''')
