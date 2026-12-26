// 各レッスンの確認で使う:サーバーを起動し、画面を開いて操作する
import { withPage } from '../html-css/browser.mjs'
import { start } from './server.mjs'

export async function withApp(run, options) {
  const server = await start(0, options)
  try {
    await withPage(async (page) => {
      const text = (sel) => page.evaluate(`[...document.querySelectorAll(${JSON.stringify(sel)})].map(e => e.innerText.trim()).join(' / ')`)
      const wait = async (sel, want) => {
        for (let i = 0; i < 100; i++) {
          if ((await text(sel)).includes(want)) return
          await new Promise((r) => setTimeout(r, 30))
        }
        throw new Error(`${sel} に「${want}」が出ない: ${await text('body')}`)
      }
      const fill = async (sel, value) => {
        await page.evaluate(`(() => { const e = document.querySelector(${JSON.stringify(sel)}); e.focus(); e.select?.() })()`)
        if (value) await page.type(value)
        else await page.evaluate(`(() => { const e = document.querySelector(${JSON.stringify(sel)}); e.value = ''; e.dispatchEvent(new Event('input', { bubbles: true })) })()`)
      }
      await run({ ...page, text, wait, fill, ...server, go: (p) => page.open(server.base + p), where: () => page.evaluate('decodeURIComponent(location.pathname + location.search)') })
    })
  } finally { server.close() }
}
