"""One read-only browser request. No network origin, credentials or user URLs."""
import argparse
import asyncio
from html import escape
import json
import os
from pathlib import Path
import shutil
import sys
from tempfile import TemporaryDirectory
from uuid import uuid4

from playwright.async_api import Error, TimeoutError, async_playwright

from fixtures import snapshot

SOURCES = ("replay", "social", "yankees")
SCENES = ("standard", "late", "partial", "denied", "stale", "timeout", "slow",
          "correction", "quiet", "final", "newgame", "empty", "switch")
MAX_ROWS = 12


def document(rows, more, summary=""):
    def article(row):
        attrs = " ".join(f'data-{key}="{escape(str(value))}"'
                         for key, value in row.items() if key != "text")
        return f'<article {attrs}>{escape(row["text"])}</article>'

    return (f'<!doctype html><meta charset=utf-8><h1>{escape(summary)}</h1>'
            + f'<main data-count="{len(rows)}">' + "".join(map(article, rows))
            + ('<span data-more>Next</span>' if more else "")
            + '</main>')


def pages_for(source, scenario, rows, summary):
    def page(items, more=False):
        return 200, document(items, more, summary)

    if scenario == "denied":
        return [(403, "Access revoked")]
    if scenario == "partial":
        return [page(rows[:1] if source == "replay" else rows[:-1], True), (503, "Page unavailable")]
    if len(rows) < 2:
        return [page(rows)]
    if source == "yankees" and scenario == "correction":
        return [page(snapshot(source, "standard")["events"], True), page(rows[::-1])]
    # Repeat a boundary item. Return out-of-order rows on the second page.
    return [page(rows[:2], True), page(rows[:0:-1])]


async def extract(context, pages, result, scenario):
    page = await context.new_page()
    origin = f"https://{uuid4().hex}.invalid/"
    events = {}
    denied = False

    def fail(reason, coverage=None):
        result.update(reason=reason, missing=[f"page {number}"],
                      coverage=coverage or ("partial" if events else "unavailable"))

    async def intercept(route):
        nonlocal denied
        req = route.request
        if (req.url != allowed or req.method != "GET" or not req.is_navigation_request()
                or req.frame != page.main_frame or req.redirected_from):
            denied = True
            await route.abort()
            return
        status, body = pages[number - 1]
        if 300 <= status < 400:
            denied = True
            await route.abort()
            return
        if scenario == "timeout" or (scenario == "slow" and number == 2):
            await asyncio.sleep(15 if scenario == "slow" else 1)
        await route.fulfill(status=status, content_type="text/html; charset=UTF-8", body=body)

    await context.route("**/*", intercept)
    for number in (1, 2):
        allowed = origin + str(number)
        try:
            response = await page.goto(allowed, timeout=100 if scenario == "timeout" else 20000)
            if denied or page.url != allowed:
                fail("Blocked unexpected request")
                break
            if response.status == 403:
                fail("Access revoked", "denied")
                break
            if not response.ok:
                fail("Page unavailable")
                break
            data = await page.evaluate("""() => ({
                summary: document.querySelector('h1')?.textContent,
                count: document.querySelector('main')?.dataset.count,
                more: !!document.querySelector('[data-more]'),
                rows: Array.from(document.querySelectorAll('main article'), n =>
                    ({...n.dataset, revision: Number(n.dataset.revision), text: n.textContent}))
            })""")
            # A missing selector or row must never certify an empty result.
            if data.get("count") != str(len(data["rows"])) or "summary" not in data:
                fail("Incomplete page")
                break
            result["summary"] = data["summary"]
            for row in data["rows"]:
                previous = events.get(row["id"])
                if not previous or previous["revision"] < row["revision"]:
                    events[row["id"]] = row
                elif previous["revision"] == row["revision"] and previous != row:
                    fail("Conflicting revision", "partial")
                    break
            if result["reason"]:
                break
            if len(events) > MAX_ROWS:
                fail("Item limit reached")
                break
            if not data["more"]:
                result["coverage"] = "complete"
                break
        except TimeoutError:
            fail("Page timed out")
            break
        except Error:
            fail("Blocked unexpected request" if denied else "Read failed")
            break
    else:
        number = 3
        fail("Page limit reached")
    result["events"] = sorted(events.values(), key=lambda r: (r["time"], r["id"]))[:MAX_ROWS]


async def read(browser, source, scenario):
    result = snapshot(source, scenario)
    pages = pages_for(source, scenario, result.pop("events"), result.pop("summary"))
    result.update(source=source, window=uuid4().hex, coverage="unavailable", missing=[], reason="",
                  freshness="stale" if scenario == "stale" else "fresh")
    context = await browser.new_context(offline=True, java_script_enabled=False,
                                        service_workers="block", accept_downloads=False)
    try:
        await extract(context, pages, result, scenario)
    finally:
        await context.close()
    if result["coverage"] in ("denied", "unavailable"):
        result["summary"] = ""
    return result


def run(coro):
    cloud = Path(__file__).resolve().parents[1] / ".cloud"
    cloud.mkdir(mode=0o700, exist_ok=True)
    with TemporaryDirectory(dir=cloud) as home:
        # Neither the Playwright driver nor Chromium needs the task environment.
        os.environ.clear()
        os.environ.update(HOME=home, TMPDIR=home, PATH="/usr/bin:/bin")
        asyncio.run(coro)


async def launch(playwright):
    return await playwright.chromium.launch(
        executable_path=shutil.which("google-chrome") or "/usr/bin/chromium", chromium_sandbox=True,
        env={"PATH": "/usr/bin:/bin", "HOME": os.environ["HOME"]},
        args=["--disable-background-networking", "--host-resolver-rules=MAP * ~NOTFOUND"])


async def main(args):
    cancelled = asyncio.Event()
    if args.watch:
        loop = asyncio.get_running_loop()

        def stop_read():
            loop.remove_reader(sys.stdin)
            cancelled.set()

        loop.add_reader(sys.stdin, stop_read)
    async with async_playwright() as playwright:
        if cancelled.is_set():
            return
        browser = await launch(playwright)
        try:
            work = asyncio.create_task(read(browser, args.source, args.scenario))
            stop = asyncio.create_task(cancelled.wait())
            await asyncio.wait([work, stop], return_when=asyncio.FIRST_COMPLETED)
            if cancelled.is_set():
                work.cancel()
                await asyncio.gather(work, return_exceptions=True)
                return
            print(json.dumps(work.result(), ensure_ascii=False, separators=(",", ":")))
        finally:
            await browser.close()


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", choices=SOURCES)
    parser.add_argument("scenario", choices=SCENES)
    parser.add_argument("--watch", action="store_true", help="stop on stdin closure")
    run(main(parser.parse_args()))
