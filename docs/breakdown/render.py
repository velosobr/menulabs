"""Render graph.html with the progress of each chunk."""
import subprocess
import sys
from pathlib import Path

FOLDER = Path(__file__).resolve().parent
BUILDER = Path.home() / "dev/privado/.agents/skills/project-breakdown/scripts/build_graph.py"

PROGRESS = """
<style>
.node .st { display: block; margin-top: 6px; font-size: 12px; font-weight: 600; }
.node.done { background: color-mix(in srgb, #1f9d6b 16%, var(--surface)); }
.node.next { background: color-mix(in srgb, #2f6fdb 18%, var(--surface)); }
.node.doing { background: color-mix(in srgb, #2f6fdb 18%, var(--surface)); }
.node.m2, .node.m3 { opacity: 0.7; border-style: dashed; }
.node.waiting-design { background: color-mix(in srgb, #e0a100 22%, var(--surface)); }
</style>
<script>
const STATUS = { done: "✓ Pronto", next: "Próximo", doing: "Em andamento", m2: "M2, depois do piloto", m3: "M3, a amadurecer", "waiting-design": "Espera o design" };
DATA.chunks.filter((c) => c.status).forEach((c) => {
  nodes[c.id].classList.add(c.status);
  nodes[c.id].insertAdjacentHTML("beforeend", `<span class="st">${STATUS[c.status]}</span>`);
});
const done = DATA.chunks.filter((c) => c.status === "done").length;
$("stats").insertAdjacentHTML("afterbegin", `<div class="stat"><b>${done} de ${DATA.chunks.filter((c) => !["m2", "m3"].includes(c.status)).length}</b><span>Prontos</span></div>`);
layoutEdges();
</script>
</body>"""

subprocess.run([sys.executable, BUILDER, FOLDER / "graph.json"], check=True)
page = FOLDER / "graph.html"
page.write_text(page.read_text(encoding="utf-8").replace("</body>", PROGRESS), encoding="utf-8")
