import { withApp } from '../check.mjs'

const sleep = (ms) => new Promise((r) => setTimeout(r, ms))
await withApp(async (p) => {
  console.log('# 「青」と打ち、すぐ「若」に変えた')
  await p.go('/lab/04/')
  await p.fill('#word', '青'); await sleep(100); await p.fill('#word', '若'); await sleep(900)
  console.log('  ' + await p.text('#bad')); console.log('  ' + await p.text('#good'))

  console.log('# サーバーが 500 を返した')
  await p.go('/orders?customer=' + encodeURIComponent('障害')); await p.wait('main', '問題')
  console.log('  ' + await p.text('[role=alert]'))

  console.log('# 空のまま登録した')
  await p.go('/orders/new'); await p.wait('main', '登録')
  await p.click('#save'); await p.wait('form', '入れてください')
  console.log('  ' + (await p.text('form .error')))

  console.log('# 直して、登録を 2 回続けて押した')
  await p.fill('#customer', '港運輸'); await p.fill('#amount', '3000')
  p.requests()
  await p.evaluate('document.querySelector("form").requestSubmit(); document.querySelector("form").requestSubmit()')
  await p.wait('dl', '港運輸')
  console.log(`  送った登録の数 ${p.requests().filter((r) => r.startsWith('POST')).length}、移った先 ${await p.where()}`)

  console.log('# サーバーが止まっているときに登録した')
  await p.evaluate('document.querySelector("nav a:last-of-type").click()'); await p.wait('main', '顧客名')
  await p.fill('#customer', '森商店'); await p.fill('#amount', '500')
  p.close(); await sleep(100)
  await p.click('#save'); await p.wait('[role=alert]', '通信')
  console.log('  ' + await p.text('[role=alert]'))
  console.log(`  入力したもの「${await p.evaluate('document.querySelector("#customer").value')}」は残っている`)
})
