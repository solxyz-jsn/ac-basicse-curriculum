import { withApp } from '../check.mjs'

const back = async (p) => { await p.evaluate('history.back()'); await new Promise((r) => setTimeout(r, 300)) }
await withApp(async (p) => {
  console.log('# 検索して、詳細を見て、戻る')
  await p.go('/orders'); await p.wait('table', 'A002')
  await p.fill('#customer', '若松'); await p.press('Enter'); await p.wait('tbody', 'A002')
  console.log(`検索した     ${await p.where()}`)
  await p.click('tbody a'); await p.wait('dl', '若松工業')
  console.log(`詳細を開いた ${await p.where()}`)
  await back(p); await p.wait('tbody', 'A002')
  console.log(`戻った       ${await p.where()}  入力欄「${await p.evaluate('document.querySelector("#customer").value')}」、${await p.text('tbody a')} だけが出ている`)
  console.log('# 番号がない、アドレスが違う')
  await p.go('/orders/Z999'); await p.wait('main', 'Z999'); console.log(`/orders/Z999 → ${await p.text('main p')}`)
  await p.go('/oders'); await p.wait('main', '見つかり'); console.log(`/oders → ${await p.text('main h2')}`)
})
for (const fallback of [false, true]) await withApp(async (p) => {
  console.log(`# サーバーの設定: ${fallback ? 'ファイルがなければ index.html を返す' : 'ファイルがなければ 404'}`)
  await p.go('/'); await p.wait('table', 'A001'); await p.click('tbody a'); await p.wait('dl', '青葉商事')
  console.log(`画面の中のリンクで ${await p.where()} → 表示できた`)
  await p.open(p.base + '/orders/A001'); await new Promise((r) => setTimeout(r, 400))
  console.log(`そこで再読み込み → ${(await p.text(fallback ? 'main dl' : 'body')).replace(/\n+/g, ' ')}`)
}, { fallback })
