"""Puts the website together in target/site: the story of the migration from this
directory, and the system document that `./mvnw verify -Dfullstack4j.docs` has written.

Fails when a link or a picture leads nowhere.
"""

import re
import shutil
import sys
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parent.parent
STORY = ROOT / "site"
DOCUMENT = ROOT / "target/fullstack4j-docs"
SITE = ROOT / "target/site"


def assemble():
    if not (DOCUMENT / "screens/full").is_dir():
        sys.exit("No system document with screenshots: run ./mvnw verify -Dfullstack4j.docs first")
    shutil.rmtree(SITE, ignore_errors=True)
    shutil.copytree(STORY, SITE, ignore=shutil.ignore_patterns("*.py", "*.md"))
    shutil.copytree(DOCUMENT, SITE / "system")
    for page in (SITE / "system").glob("*.html"):
        html = page.read_text(encoding="utf-8")
        # the way back to the story
        html = html.replace("</ul></nav>", '<li><a href="../index.html">The migration</a></li></ul></nav>', 1)
        # an address for every requirement
        html = re.sub(r'<li>(<span class="chip [^>]*>[^<]*</span> <span class="id">(R[\d.]+)</span>)',
                      r'<li id="\2">\1', html)
        page.write_text(html, encoding="utf-8")


def broken():
    pages = {page: page.read_text(encoding="utf-8") for page in SITE.rglob("*.html")}
    ids = {page: set(re.findall(r'\bid="([^"]+)"', html)) for page, html in pages.items()}
    for page, html in pages.items():
        for link in re.findall(r'\b(?:href|src)="([^"]+)"', html):
            if re.match(r"[a-z]+:", link):
                continue
            path, _, anchor = unquote(link).partition("#")
            target = (page.parent / path).resolve() if path else page
            if target.is_dir():
                target = target / "index.html"
            if not target.is_file() or (anchor and anchor not in ids.get(target, ())):
                yield f"{page.relative_to(SITE)}: {link}"


assemble()
problems = list(broken())
if problems:
    sys.exit("Links that lead nowhere:\n  " + "\n  ".join(problems))
print(f"{SITE}/index.html")
