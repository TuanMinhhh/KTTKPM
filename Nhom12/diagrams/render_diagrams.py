# -*- coding: utf-8 -*-
"""
Xuất các sơ đồ Mermaid (diagrams/src/*.mmd) ra ảnh PNG (diagrams/*.png).
Yêu cầu: pip install playwright ; máy có Google Chrome.
Chạy:    python diagrams/render_diagrams.py
Có thể sửa sơ đồ trực tiếp tại https://mermaid.live bằng cách dán nội dung file .mmd.
"""
import html
import pathlib
import sys

from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parent
SRC = ROOT / "src"

PAGE = """<!doctype html><html><head><meta charset="utf-8">
<style>body{margin:0;padding:24px;background:#fff;font-family:'Segoe UI',Arial,sans-serif}</style>
<script src="https://cdn.jsdelivr.net/npm/mermaid@10.9.1/dist/mermaid.min.js"></script>
</head><body><pre class="mermaid">%s</pre>
<script>
mermaid.initialize({startOnLoad:false, theme:'default', securityLevel:'loose',
  flowchart:{htmlLabels:true, curve:'basis'}, sequence:{mirrorActors:false, useMaxWidth:false},
  themeVariables:{fontFamily:'Segoe UI, Arial, sans-serif', fontSize:'15px'}});
mermaid.run().then(()=>{document.body.dataset.done='1'}).catch(e=>{document.body.dataset.error=String(e)});
</script></body></html>"""


def main():
    files = sorted(SRC.glob("*.mmd"))
    if len(sys.argv) > 1:
        files = [f for f in files if any(a in f.name for a in sys.argv[1:])]
    with sync_playwright() as p:
        browser = p.chromium.launch(channel="chrome", headless=True)
        for f in files:
            page = browser.new_page(viewport={"width": 1800, "height": 1200}, device_scale_factor=2)
            page.set_content(PAGE % html.escape(f.read_text(encoding="utf-8")), wait_until="networkidle")
            page.wait_for_function("document.body.dataset.done || document.body.dataset.error", timeout=30000)
            err = page.evaluate("document.body.dataset.error")
            if err:
                print("LỖI", f.name, err)
            else:
                page.locator("pre.mermaid svg").screenshot(path=str(ROOT / (f.stem + ".png")))
                print("OK ", f.stem + ".png")
            page.close()
        browser.close()


if __name__ == "__main__":
    main()
