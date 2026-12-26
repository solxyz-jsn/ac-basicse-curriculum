import { withPage } from '../../html-css/browser.mjs'
import { start } from '../server.mjs'

const server = await start(0)
await withPage(async page => {
  const text = s => page.evaluate(`document.querySelector('${s}').textContent`)
  const add = async (product, price, quantity) => {
    await page.evaluate(`(() => { const set = (id, v) => { document.querySelector(id).value = v }
      set('#product', ${JSON.stringify(product)}); set('#price', '${price}'); set('#quantity', '${quantity}') })()`)
    await page.click('button[type=submit]')
  }
  const count = () => page.evaluate(`document.querySelectorAll('#rows tr').length`)

  for (const file of ['before.html', 'index.html']) {
    console.log(`== ${file}`)
    await page.open(`${server.url}/01/${file}`)
    await add('ナット', 10, 20)
    console.log('500 円の行に、10 円 × 20 個を足した合計:', await text('#total'))
    await page.click('#rows tr:last-child .delete')
    console.log('足した行の「削除」を押した後の行数:', await count())
    await page.click('#rows tr:first-child .delete')
    console.log('はじめからある行の「削除」を押した後の行数:', await count())
    page.logs()
    await add('<img src=x onerror="console.log(\'入力した文字がプログラムとして動いた\')">', 1, 1)
    await new Promise(r => setTimeout(r, 300))
    console.log('タグを含む商品名を入れたとき:', page.logs().find(l => l.startsWith('入力')) ?? '文字のまま表示された')
  }

  console.log('== index.html の入力チェック')
  await page.open(`${server.url}/01/`)
  for (const [p, a, b] of [['', '10', '1'], ['ナット', '-5', '1'], ['ナット', '10', '1.5'], ['ナット', '１０', '1']]) {
    await add(p, a, b)
    console.log(`商品名「${p}」単価「${a}」数量「${b}」→ ${await text('#error') || '(エラーなし)'}`)
  }
})
server.stop()
