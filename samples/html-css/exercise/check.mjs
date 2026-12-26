// 総合演習の採点。使い方: node check.mjs [HTML ファイル]
import { withPage } from '../browser.mjs'

const file = process.argv[2] ?? 'index.html'
let ng = 0
const judge = (name, ok) => { console.log(`${ok ? 'OK' : 'NG'}  ${name}`); if (!ok) ng++ }

await withPage(async page => {
  const overflow = () => page.evaluate('document.documentElement.scrollWidth > innerWidth + 1')
  const columns = () => page.evaluate(`new Set([...document.querySelectorAll('input, select')].map(e => Math.round(e.getBoundingClientRect().x))).size`)

  await page.size(1280)
  await page.open(file)
  judge('ページの言語と題名がある', await page.evaluate(`document.documentElement.lang === 'ja' && document.title.trim() !== ''`))
  judge('h1 の見出しが 1 つある', await page.evaluate(`document.querySelectorAll('h1').length === 1`))
  judge('すべての入力欄に名前(ラベル)がある', await page.evaluate(
    `[...document.querySelectorAll('input, select, textarea')].every(e => e.labels.length > 0 || e.ariaLabel)`))
  judge('すべての入力欄の値が送られる(name がある)', await page.evaluate(
    `[...document.querySelectorAll('input, select, textarea')].every(e => e.name)`))
  judge('文字のコントラスト比が 4.5 以上(背景は白)', await page.evaluate(`(() => {
    const light = c => { const [r, g, b] = c.match(/[0-9.]+/g).map(v => v / 255).map(v => v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4)
      return 0.2126 * r + 0.7152 * g + 0.0722 * b }
    return [...document.body.querySelectorAll('*')].filter(e => [...e.childNodes].some(n => n.nodeType === 3 && n.data.trim()))
      .filter(e => !e.matches('button, script, style, option'))
      .every(e => 1.05 / (light(getComputedStyle(e).color) + 0.05) >= 4.5)
  })()`))
  judge('幅 1280 で、入力欄が 2 列にそろう', await columns() === 2)
  judge('幅 1280 で、横にはみ出さない', !await overflow())

  const reached = []
  let ring = true
  for (let i = 0; i < 12; i++) {
    await page.press('Tab')
    const at = await page.evaluate(`document.activeElement === document.body ? '' : (document.activeElement.name || document.activeElement.textContent.trim() || document.activeElement.tagName)`)
    if (!at || reached.includes(at)) break
    reached.push(at)
    ring &&= await page.evaluate(`getComputedStyle(document.activeElement).outlineStyle !== 'none'`)
  }
  judge('Tab で登録ボタンと「入力を消す」に届く', reached.includes('登録') && reached.includes('入力を消す'))
  judge('選んでいる場所の枠が見える', reached.length > 0 && ring)

  await page.open(file)
  await page.evaluate(`[...document.querySelectorAll('button, .button')].find(e => e.textContent.trim() === '登録').click()`)
  await new Promise(r => setTimeout(r, 500))
  judge('必須が空のままでは送られない', await page.sent() === '(送られていない)')

  await page.size(375, 800, true)
  await page.open(file)
  judge('スマートフォン(幅 375)で、1 列に並び、横にはみ出さない',
    await page.evaluate('document.documentElement.clientWidth') === 375 && await columns() === 1 && !await overflow())
})
console.log(ng ? `${ng} 件が NG` : 'すべて OK')
