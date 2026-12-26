// 総合演習の採点。使い方: node check.mjs [フォルダー]
import { withPage } from '../../html-css/browser.mjs'
import { start } from '../server.mjs'

const folder = process.argv[2] ?? '.'
const server = await start(0)
const sleep = ms => new Promise(r => setTimeout(r, ms))
let ng = 0
const judge = (name, ok) => { console.log(`${ok ? 'OK' : 'NG'}  ${name}`); if (!ok) ng++ }

await withPage(async page => {
  const open = () => page.open(`${server.url}/exercise/${folder === '.' ? '' : folder + '/'}`)
  const search = async (customer, from = '', to = '', wait = 350) => {
    await page.evaluate(`document.querySelector('#customer').value = '${customer}'; document.querySelector('#from').value = '${from}';
      document.querySelector('#to').value = '${to}'; document.querySelector('#search').requestSubmit()`).catch(() => {})
    await sleep(wait)
  }
  const rows = () => page.evaluate(`[...document.querySelectorAll('#rows tr')].map(tr => tr.cells[0].textContent).join(' ')`)
  const text = id => page.evaluate(`document.querySelector('#${id}').textContent.trim()`)

  await open()
  await search('若松')
  judge('画面を読み込み直さずに、一覧が変わる', await page.evaluate('location.search') === '' && await rows() === 'A002')
  judge('件数が出る', /1\s*件/.test(await text('status')))
  judge('金額が 80,000 のように区切られる', await page.evaluate(`document.querySelector('#rows')?.textContent.includes('80,000')`))
  await search('', '2026-12-02', '2026-12-12')
  judge('受注日で絞り込める', await rows() === 'A002 A003')
  await search('存在しない')
  judge('0 件のとき、そのことを文で伝える', await rows() === '' && await text('status') !== '' && !/検索して/.test(await text('status')))
  await search('港')
  judge('記号を含む得意先名が、文字のまま出る', await page.evaluate(`document.querySelector('#rows')?.textContent.includes('<b>東</b>')`))

  await open()
  await search('若松')
  await search('', '2026-12-31', '2026-12-01')
  judge('「から」が「まで」より後なら、エラーを出して検索しない', await text('error') !== '' && await rows() === 'A002')
  await search('若松')
  judge('正しく直して検索すると、エラーが消える', await text('error') === '' && await rows() === 'A002')
  await search('エラー')
  judge('サーバーのエラーを、文で伝える', await text('error') !== '')

  await open()
  await search('青葉', '', '', 0)
  await search('若松', '', '', 1000)
  judge('続けて検索したとき、後の検索の結果が残る', await rows() === 'A002')
})
server.stop()
console.log(ng ? `${ng} 件が NG` : 'すべて OK')
