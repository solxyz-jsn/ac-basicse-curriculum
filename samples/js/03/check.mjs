import { withPage } from '../../html-css/browser.mjs'
import { start } from '../server.mjs'

const server = await start(0)
await withPage(async page => {
  const result = () => page.evaluate(`document.querySelector('#result').textContent`)

  await page.open(`${server.url}/03/classic.html`)
  console.log('昔ながらの読み込み方で format(12000):', await result())
  await page.open(`${server.url}/03/`)
  console.log('モジュールで 1999 円の税込:', await result())
  console.log('外から RATE_PERCENT や withTax が見えるか:', await page.evaluate('typeof RATE_PERCENT + " / " + typeof withTax'))

  page.logs()
  await page.open(`${server.url}/03/order.html`)
  console.log('== 動いた順番')
  for (const l of page.logs()) console.log(l)
  await page.click('button')
  console.log('onclick="save()" を押す →', page.logs()[0])

  await page.open('index.html')  // サーバーを通さず、ファイルを直接開く
  console.log('ファイルを直接開いたとき(file://):', await result() || '(計算されない)')
})
server.stop()
