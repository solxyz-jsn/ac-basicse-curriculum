import { withPage } from '../../html-css/browser.mjs'
import { start } from '../server.mjs'

const server = await start(0)
const sleep = ms => new Promise(r => setTimeout(r, ms))
await withPage(async page => {
  const search = async customer => {
    await page.evaluate(`document.querySelector('#customer').value = '${customer}'; document.querySelector('#search').requestSubmit()`)
  }
  const shown = () => page.evaluate(`[...document.querySelectorAll('#orders li')].map(li => li.textContent.slice(0, 9)).join(' / ') || '(なし)'`)
  const status = () => page.evaluate(`document.querySelector('#status').textContent`)

  await page.open(`${server.url}/02/`)
  console.log('== 書いた順と、動く順')
  await page.evaluate(`(async () => {
    console.log('1. 送る')
    const promise = fetch('/api/orders').then(r => { console.log('3. 届いた: ' + r.status) })
    console.log('2. 次の行')
    await promise
  })()`)
  for (const l of page.logs()) console.log(l)
  console.log('await を忘れると:', await page.evaluate(`(() => { const r = fetch('/api/orders'); return String(r) + ' / r.ok は ' + r.ok })()`))

  console.log('== fetch が失敗と見なすもの')
  for (const [name, url] of [['200', '/api/orders'], ['404', '/api/none'], ['500', '/api/orders?customer=エラー'], ['サーバーにつながらない', 'http://localhost:1/']])
    console.log(`${name}:`, await page.evaluate(`fetch('${url}').then(r => '成功扱い。ok は ' + r.ok, e => '例外 ' + e.name)`))
  page.logs()

  console.log('== 3 回の検索を、順番に待つか、同時に待つか(1 回 0.1 秒以上かかる)')
  console.log('順番:', await page.evaluate(`(async () => { const t = performance.now(); for (let i = 0; i < 3; i++) await fetch('/api/orders?n=' + i); return performance.now() - t >= 300 })()`) ? '0.3 秒以上' : '0.3 秒未満')
  console.log('同時:', await page.evaluate(`(async () => { const t = performance.now(); await Promise.all([0, 1, 2].map(i => fetch('/api/orders?m=' + i))); return performance.now() - t < 300 })()`) ? '0.3 秒未満' : '0.3 秒以上')

  for (const file of ['before.html', 'index.html']) {
    console.log(`== ${file}`)
    await page.open(`${server.url}/02/${file}`)
    await search('青葉')   // 0.6 秒かかる
    await search('若松')   // 0.1 秒で届く
    await sleep(350)
    console.log('「青葉」の直後に「若松」を検索。0.35 秒後:', await shown())
    await sleep(700)
    console.log('1 秒後:', await shown())
    page.logs()
    await search('エラー')
    await sleep(400)
    console.log('サーバーがエラーのとき:', await status() || '(何も表示されない)')
    console.log('コンソール:', page.logs()[0]?.replace(/\s+at .*/s, '') ?? '(なし)')
  }

  console.log('== 登録(POST)')
  for (const amount of ['12000', '"12000"'])
    console.log(`amount が ${amount}:`, await page.evaluate(`fetch('/api/orders', { method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ customer: '青葉商事', amount: ${amount} }) }).then(async r => r.status + ' ' + JSON.stringify(await r.json()))`))
})
server.stop()
