#!/usr/bin/env python3
"""Present only the named native fixture readbacks from a successful API 28 run."""
import base64
from pathlib import Path

from read import async_playwright, launch, run

CLOUD = Path(__file__).resolve().parents[1] / ".cloud"
PANELS = [
    ("Frozen review", ("abc", "Three distinct IDs"), ("bc", "After viewing A"),
     ("late", "D arrives out of order"), ("verified", "After acknowledging D")),
    ("Between innings", ("inning", "What changed"), ("plays", "Scoring log"),
     ("inning-exit", "Done"), ("quiet", "Quiet return")),
    ("Selected group", ("posts", "Since 6:30 PM"), ("meetup", "Open one group"),
     ("posts-exit", "Done"), ("remaining", "Four posts remain")),
    ("Rover", ("board", "Before rotation"), ("chat", "Move in chat"),
     ("resumed", "Reopen the board"), ("offline-board", "Retry after restart")),
    ("Limits", ("missing", "No prior visit"), ("posts-partial", "Partial coverage"),
     ("posts-denied", "Access revoked"), ("offline-review", "Dated local copy")),
]


async def render():
    output = CLOUD / "walkthrough"
    output.mkdir(exist_ok=True)
    async with async_playwright() as playwright:
        browser = await launch(playwright)
        page = await browser.new_page(offline=True, viewport={"width": 2296, "height": 1190})
        for number, (title, *panels) in enumerate(PANELS, 1):
            html = """<!doctype html><meta charset=utf-8>
                <meta http-equiv="Content-Security-Policy" content="default-src 'none'; img-src data:; style-src 'unsafe-inline'">
                <style>
                body{margin:32px;background:#08151f;color:#f1f9fc;font:28px sans-serif}
                header,main{display:flex;justify-content:space-between;align-items:center}
                header{height:58px;font:bold 42px sans-serif}small{font:26px sans-serif;color:#acc4ce}
                section{margin-top:20px;color:#76f0ce}
                div{width:540px;height:981px;overflow:hidden;margin-top:14px}
                img{display:block;margin-top:-33px}
                </style>"""
            html += f"<header>{number:02} · {title}<small>Intent OS / Synthetic fixture / API 28</small></header><main>"
            for key, label in panels:
                data = base64.b64encode((CLOUD / "evidence" / f"{key}.png").read_bytes()).decode()
                html += f'<section>{label}<div><img src="data:image/png;base64,{data}"></div></section>'
            await page.set_content(html + "</main>")
            assert await page.evaluate("""() => [...document.images].every(i =>
                i.naturalWidth === 540 && i.naturalHeight === 1080)""")
            await page.screenshot(path=output / f"{number}.png")
        await browser.close()


if __name__ == "__main__":
    run(render())
