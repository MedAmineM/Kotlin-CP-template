#!/usr/bin/env python3
"""Builds docs/index.html: a single self-contained, offline, searchable reference of the whole repo.

    pip install pygments markdown
    python3 tools/build_docs.py
"""
import html
import json
import os
import re
import sys

import markdown
from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import KotlinLexer, BashLexer

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REPO_URL = "https://github.com/MedAmineM/Kotlin-CP-template/blob/main/"
CATEGORY_ORDER = ["Start here", "Data Structures", "Graphs", "Math", "Strings", "Geometry", "Misc", "Kotlin tricks"]
KEYS = ["Name", "Category", "Tags", "Requires", "Complexity", "Description", "Usage"]


def hl(code, lexer=None):
    return highlight(code, lexer or KotlinLexer(), HtmlFormatter(nowrap=True))


def slug(s):
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")


def inline_md(s):
    s = html.escape(s)
    return re.sub(r"`([^`]+)`", r"<code>\1</code>", s)


def parse_snippet(path):
    src = open(path, encoding="utf-8").read()
    m = re.match(r"\s*/\*\*(.*?)\*/\s*\n", src, re.S)
    if not m:
        sys.exit(f"{path}: missing doc header")
    body = src[m.end():].rstrip() + "\n"
    fields, cur = {}, None
    for raw in m.group(1).split("\n"):
        line = re.sub(r"^\s*\* ?", "", raw)
        km = re.match(r"(%s):\s?(.*)$" % "|".join(KEYS), line)
        if km and (cur != "Usage" or km.group(1) == "Usage"):
            cur = km.group(1)
            fields[cur] = [km.group(2)] if km.group(2) else []
        elif cur:
            fields[cur].append(line)
    get = lambda k: "\n".join(fields.get(k, [])).strip()
    usage_lines = fields.get("Usage", [])
    while usage_lines and not usage_lines[-1].strip():
        usage_lines.pop()
    indent = min((len(l) - len(l.lstrip()) for l in usage_lines if l.strip()), default=0)
    usage = "\n".join(l[indent:] for l in usage_lines)
    name = get("Name")
    return {
        "id": slug(name),
        "kind": "snippet",
        "name": name,
        "category": get("Category"),
        "tags": [t.strip() for t in re.split(r",\s*", " ".join(fields.get("Tags", []))) if t.strip()],
        "requires": [r.strip() for r in get("Requires").split(",") if r.strip()],
        "complexity": get("Complexity"),
        "description": " ".join(l.strip() for l in fields.get("Description", [])),
        "usage": usage,
        "code": body,
        "path": os.path.relpath(path, ROOT),
        "lines": body.count("\n"),
    }


def parse_trick(path):
    src = open(path, encoding="utf-8").read()
    m = re.match(r"---\n(.*?)\n---\n", src, re.S)
    meta = dict(re.findall(r"^(\w+):\s*(.*)$", m.group(1), re.M))
    md = src[m.end():]
    body = markdown.markdown(md, extensions=["fenced_code", "tables", "codehilite"],
                             extension_configs={"codehilite": {"css_class": "hl", "guess_lang": False}})
    text = re.sub(r"<[^>]+>", " ", body)
    return {
        "id": slug(meta["title"]), "kind": "trick", "name": meta["title"], "category": "Kotlin tricks",
        "tags": [t.strip() for t in meta.get("tags", "").split(",") if t.strip()],
        "requires": [], "complexity": "", "description": "", "usage": "", "code": "",
        "html": body, "text": html.unescape(text), "path": os.path.relpath(path, ROOT), "lines": 0,
    }


def start_entries():
    out = []
    def add(name, path, desc, tags, usage="", lexer=None):
        code = open(os.path.join(ROOT, path), encoding="utf-8").read()
        out.append({"id": slug(name), "kind": "file", "name": name, "category": "Start here", "tags": tags,
                    "requires": [], "complexity": "", "description": desc, "usage": usage, "code": code,
                    "path": path, "lines": code.count("\n"), "lexer": lexer or "kotlin"})
    add("Contest template", "template/Main.kt",
        "The file to open when a round starts. Write `solve()` (multi-test by default, change `run()` for a single test). "
        "Includes a byte-level fast reader (`int()`, `long()`, `ints(n)`, `edges(m)`, `grid(n)`), a buffered writer (`out`), "
        "a 512 MB-stack runner that turns crashes into RE, `dbg()` that only prints with LOCAL=1, `safeSort`, "
        "`lowerBound`/`upperBound`, `firstTrue` binary search, `powMod`, `isqrt`, `ceilDiv`, `pack`/`hi`/`lo` and locale-safe `fmt`. "
        "Paste snippets below the library line: every snippet is namespaced so they never clash.",
        ["template", "main", "fast io", "reader", "writer", "solve", "multi test", "debug"],
        "fun solve() {\n    val n = int()\n    val a = ints(n)\n    out.println(a.sum())\n}")
    add("Interactive template", "template/Interactive.kt",
        "Same reader, but `ask(...)` and `answer(...)` print `? ...` / `! ...` and flush every time. Exits cleanly when the judge answers -1.",
        ["interactive", "flush", "query", "template"], 'val reply = ask(mid)          // prints "? mid", flushes, reads a token\nanswer(x)                     // prints "! x" and flushes')
    add("Stress tester: generator", "stress/Gen.kt",
        "Edit `gen` to print one random small test. Override `check` when several answers are accepted or output is floating point.",
        ["stress test", "generator", "random", "checker"], "./scripts/stress.sh Main.kt 20000")
    add("Stress tester: brute force", "stress/Brute.kt",
        "Slow but obviously correct solution sharing the template's `int()` / `out`. The harness runs it and your `run()` on the same input.",
        ["stress test", "brute force", "naive"])
    add("Stress tester: harness", "stress/Stress.kt",
        "In-process harness (no edits needed): runs thousands of tests in one JVM, reports wrong answer, crash or timeout with the failing input saved to build/fail.txt.",
        ["stress test", "harness", "timeout", "crash"], "./scripts/stress.sh Main.kt [iterations] [seed] [timeoutMs]")
    add("Scripts", "scripts/run.sh",
        "`run.sh` compiles once and runs on input files, diffing against .out/.ans files. Also: `test.sh` (library self-test), "
        "`bench.sh` (timings at 2·10⁵–10⁶), `stress.sh`, `stress-bb.sh` (black-box, any language).",
        ["run", "compile", "scripts", "local testing"], "./scripts/run.sh Main.kt tests/*.in", "bash")
    return out


def main():
    snippets = []
    for d, _, files in sorted(os.walk(os.path.join(ROOT, "lib"))):
        for f in sorted(files):
            if f.endswith(".kt"):
                snippets.append(parse_snippet(os.path.join(d, f)))
    snippets.sort(key=lambda e: e["name"].lower())
    tricks = [parse_trick(os.path.join(ROOT, "tricks", f)) for f in sorted(os.listdir(os.path.join(ROOT, "tricks"))) if f.endswith(".md")]
    entries = start_entries() + snippets + tricks

    # map class/object names to entries so "Requires: PrimHeap" resolves
    by_symbol = {}
    for e in snippets:
        for sym in re.findall(r"^(?:class|object|data class)\s+(\w+)", e["code"], re.M):
            by_symbol[sym] = e["id"]
    for e in entries:
        e["requires"] = [by_symbol.get(r, slug(r)) for r in e["requires"]]
        e["provides"] = re.findall(r"^(?:class|object|data class)\s+(\w+)", e["code"], re.M) if e["kind"] == "snippet" else []
    ids = {e["id"] for e in entries}
    for e in entries:
        for r in e["requires"]:
            if r not in ids:
                sys.exit(f"{e['name']}: unknown requirement {r}")

    cats = [c for c in CATEGORY_ORDER if any(e["category"] == c for e in entries)]
    unknown = {e["category"] for e in entries} - set(cats)
    if unknown:
        sys.exit(f"unknown categories {unknown}")

    names = {e["id"]: e["name"] for e in entries}
    sections = []
    nav = []
    for c in cats:
        items = [e for e in entries if e["category"] == c]
        links = "".join('<li><a href="#%s" data-nav="%s">%s</a></li>' % (e["id"], e["id"], html.escape(e["name"])) for e in items)
        nav.append('<li class="navcat"><a href="#cat-%s">%s</a><span>%d</span><ul>%s</ul></li>' % (slug(c), html.escape(c), len(items), links))
        parts = [f'<section class="cat" id="cat-{slug(c)}"><h2 class="cat-title">{html.escape(c)}</h2>']
        for e in items:
            a = [f'<article class="entry" id="{e["id"]}" data-id="{e["id"]}">',
                 f'<header><h3><a href="#{e["id"]}" class="anchor">{html.escape(e["name"])}</a></h3>']
            if e["complexity"]:
                a.append(f'<p class="cx">{inline_md(e["complexity"])}</p>')
            a.append("</header>")
            if e["kind"] == "trick":
                a.append(f'<div class="prose">{e["html"]}</div>')
            else:
                if e["description"]:
                    a.append(f'<p class="desc">{inline_md(e["description"])}</p>')
                if e["requires"]:
                    a.append('<p class="req">Needs ' + ", ".join(f'<a href="#{r}">{html.escape(names[r])}</a>' for r in e["requires"]) +
                             '. <em>Copy with dependencies includes them.</em></p>')
                if e["usage"]:
                    lex = BashLexer() if e.get("lexer") == "bash" or e["usage"].startswith("./") else KotlinLexer()
                    a.append(f'<pre class="usage hl">{hl(e["usage"], lex)}</pre>')
                lex = BashLexer() if e.get("lexer") == "bash" else KotlinLexer()
                btns = f'<button class="copy" data-copy="{e["id"]}">Copy</button>'
                if e["requires"]:
                    btns += f'<button class="copy deps" data-copy="{e["id"]}" data-deps="1">Copy with dependencies</button>'
                a.append(f'<div class="codebar">{btns}<a class="src" href="{REPO_URL}{e["path"]}">{html.escape(e["path"])}</a>'
                         + (f'<span class="tested" title="Checked against a brute force in test/">tested against brute force</span>' if e["kind"] == "snippet" else "")
                         + '</div>')
                a.append(f'<details class="code"{" open" if e["kind"] == "file" and e["lines"] < 60 else ""}>'
                         f'<summary>Show code <span>{e["lines"]} lines</span></summary><pre class="hl">{hl(e["code"], lex)}</pre></details>')
            if e["tags"]:
                a.append('<p class="tags">' + "".join(f'<span>{html.escape(t)}</span>' for t in e["tags"]) + "</p>")
            a.append("</article>")
            parts.append("".join(a))
        parts.append("</section>")
        sections.append("".join(parts))

    data = [{
        "id": e["id"], "name": e["name"], "cat": e["category"], "tags": e["tags"], "req": e["requires"],
        "desc": e["description"] or e.get("text", "")[:4000], "cx": e["complexity"], "code": e["code"],
        "usage": e["usage"], "provides": e.get("provides", []),
    } for e in entries]

    css_light = HtmlFormatter(style="xcode").get_style_defs(".hl")
    css_dark = HtmlFormatter(style="github-dark").get_style_defs('[data-theme="dark"] .hl')
    css_dark = re.sub(r'\[data-theme="dark"\] \.hl\s*\{[^}]*background[^}]*\}', "", css_dark)
    css_light = re.sub(r"\.hl\s*\{\s*background[^}]*\}", "", css_light)
    css_light = re.sub(r"\.hl \.hll[^}]*\}", "", css_light)
    css_dark = re.sub(r'\[data-theme="dark"\] \.hl \.hll[^}]*\}', "", css_dark)

    tpl = open(os.path.join(ROOT, "tools", "docs_template.html"), encoding="utf-8").read()
    n_snip = len(snippets)
    page = (tpl.replace("{{NAV}}", "".join(nav))
               .replace("{{SECTIONS}}", "".join(sections))
               .replace("{{DATA}}", json.dumps(data).replace("</", "<\\/"))
               .replace("{{PYGMENTS_LIGHT}}", css_light)
               .replace("{{PYGMENTS_DARK}}", css_dark)
               .replace("{{N_SNIPPETS}}", str(n_snip))
               .replace("{{N_TRICKS}}", str(len(tricks))))
    os.makedirs(os.path.join(ROOT, "docs"), exist_ok=True)
    with open(os.path.join(ROOT, "docs", "index.html"), "w", encoding="utf-8") as f:
        f.write(page)
    print(f"docs/index.html: {n_snip} snippets, {len(tricks)} tricks, {len(entries)} entries, {len(page) // 1024} KB")


if __name__ == "__main__":
    main()
