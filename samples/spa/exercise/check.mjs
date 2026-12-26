import { withPage } from '../../html-css/browser.mjs'
import { start } from './server.mjs'

const server = await start(0)
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))
await withPage(async (p) => {
  const body = () => p.evaluate('document.body.innerText')
  const go = async (path) => { await p.open(server.base + path); await sleep(300) }
  const fill = async (sel, v) => { await p.evaluate(`(() => { const e = document.querySelector('${sel}'); e.focus(); e.select() })()`); await p.type(v) }
  const val = (sel) => p.evaluate(`document.querySelector('${sel}')?.value`)
  const alert = () => p.evaluate(`document.querySelector('[role=alert]')?.innerText ?? ''`)
  const test = async (title, f) => {
    let ok = false
    try { ok = !!(await f()) } catch { /* 部品がない */ }
    console.log((ok ? '○ ' : '× ') + title)
  }
  await test('一覧に 3 件出る', async () => { await go('/stocks'); const t = await body(); return ['六角ねじ', '平ねじ', '座金'].every((x) => t.includes(x)) })
  await test('Enter で検索でき、条件がアドレスに入る', async () => {
    await fill('#name', '座金'); await p.press('Enter'); await sleep(300)
    return !(await body()).includes('六角ねじ') && (await p.evaluate('decodeURIComponent(location.search)')).includes('name=座金')
  })
  await test('条件の付いたアドレスを開くと、同じ結果になる', async () => { await go('/stocks?name=' + encodeURIComponent('平')); const t = await body(); return t.includes('平ねじ') && !t.includes('座金') && await val('#name') === '平' })
  await test('0 件の案内', async () => { await go('/stocks?name=zzz'); return (await body()).includes('該当する商品はありません') })
  await test('失敗の案内', async () => { await go('/stocks?name=' + encodeURIComponent('障害')); return (await alert()).length > 0 })
  await test('遅れて届いた前の結果で、上書きされない', async () => {
    await go('/stocks'); await fill('#name', 'ね'); await p.press('Enter'); await fill('#name', '座金'); await p.press('Enter'); await sleep(900)
    const t = await body(); return t.includes('座金') && !t.includes('六角ねじ')
  })
  await test('400 の誤りが出て、入力が残る', async () => { await go('/stocks/new'); await fill('#code', 'X1'); await fill('#name', 'ばね'); await fill('#quantity', '5'); await p.click('#save'); await sleep(500); return (await body()).includes('P と数字 5 桁') && await val('#name') === 'ばね' })
  await test('409 が role="alert" に出て、入力が残る', async () => { await fill('#code', 'P00001'); await p.click('#save'); await sleep(500); return (await alert()).includes('もう使われています') && await val('#name') === 'ばね' })
  await test('2 回続けて送っても、登録は 1 回', async () => {
    await fill('#code', 'P00004'); server.requests()
    await p.evaluate('document.querySelector("form").requestSubmit(); document.querySelector("form").requestSubmit()'); await sleep(800)
    return server.requests().filter((m) => m === 'POST').length === 1
  })
  await test('登録した後、一覧に移り、足したものが見える', async () => (await p.evaluate('location.pathname')) === '/stocks' && (await body()).includes('ばね'))
})
server.close()
