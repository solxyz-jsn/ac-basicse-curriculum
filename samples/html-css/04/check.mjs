import { withPage } from '../browser.mjs'

/** WCAG の定義による、文字色と背景色のコントラスト比 */
const contrast = (a, b) => {
  const light = c => {
    const [r, g, b] = c.match(/\w\w/g).map(h => parseInt(h, 16) / 255).map(v => v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
  }
  const [x, y] = [light(a), light(b)].sort((p, q) => q - p)
  return (Math.floor((x + 0.05) / (y + 0.05) * 100) / 100).toFixed(2)
}

await withPage(async page => {
  const here = () => page.evaluate(`(() => { const e = document.activeElement; return e === document.body ? '(どこも選ばれていない)'
    : e.id === 'quantity' ? '数量の入力欄' : e.textContent.trim() })()`)
  const text = selector => page.evaluate(`document.querySelector('${selector}').textContent`)

  for (const file of ['before.html', 'index.html']) {
    console.log(`== ${file}`)
    await page.open(file)
    const stops = []
    for (let i = 0; i < 10; i++) {
      await page.press('Tab')
      const at = await here()
      if (at.startsWith('(') || stops.includes(at)) break
      stops.push(at)
    }
    console.log('Tab で移る順番:', stops.join(' → '))
    await page.evaluate(`document.querySelector('#quantity').focus(); 1`)
    console.log('選んでいる場所の枠:', await page.evaluate(`getComputedStyle(document.activeElement).outlineStyle`) === 'none' ? '見えない' : '見える')
  }

  console.log('== index.html をキーボードだけで操作する')
  await page.open('index.html')
  await page.press('Tab')
  await page.press('Enter')
  console.log('「本文へ移る」で Enter → 次の Tab:', (await page.press('Tab'), await here()))
  await page.press('Enter')
  console.log('空のまま Enter → 選ばれている場所:', await here(), '/', await text('#quantity-error'))
  await page.type('3')
  await page.press('Enter')
  console.log('3 を入れて Enter →', await text('#result'))
  await page.press('Tab')
  await page.press('Tab')
  await page.press('Space')
  console.log('取り消すボタンで Space → 選ばれている場所:', await here())
  const inside = []
  for (let i = 0; i < 4; i++) { await page.press('Tab'); inside.push(await page.evaluate(`document.activeElement.closest('dialog, form, nav')?.tagName ?? 'BODY'`)) }
  console.log('確認画面で Tab を 4 回 → 後ろの画面に移ったか:', inside.some(t => t === 'FORM' || t === 'NAV') ? '移った' : '移らない')
  await page.press('Escape')
  console.log('Esc → 確認画面は', await page.evaluate(`document.querySelector('dialog').open`) ? '開いたまま' : '閉じた', '/ 選ばれている場所:', await here())

  console.log('== 白い背景とのコントラスト比(ふつうの大きさの文字は 4.5 以上)')
  for (const c of ['#999999', '#777777', '#767676', '#595959', '#b00020']) console.log(`${c}: ${contrast(c, '#ffffff')}`)
})
