"""Capture the USB's offline windows through the repository's sandboxed browser."""
import json
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "sources"))
import read


async def record(dest):
    dest.mkdir(exist_ok=True)
    async with read.async_playwright() as playwright:
        browser = await read.launch(playwright)
        try:
            for source in read.SOURCES:
                for scene in read.SCENES:
                    if scene == "slow":
                        continue
                    data = await read.read(browser, source, scene)
                    expected = {"stale": "complete", "denied": "denied", "partial": "partial",
                                "timeout": "unavailable"}.get(scene, "complete")
                    if data["coverage"] != expected:
                        raise RuntimeError((source, scene, data["reason"]))
                    (dest / f"{source}-{scene}.json").write_text(json.dumps(data))
        finally:
            await browser.close()


read.run(record(Path(sys.argv[1])))
