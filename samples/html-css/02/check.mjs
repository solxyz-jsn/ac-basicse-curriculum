import { withPage } from '../browser.mjs'

await withPage(async page => {
  const fields = () => page.evaluate(`[...document.querySelectorAll('.conditions > div')]
    .map(e => { const r = e.getBoundingClientRect(); return { x: Math.round(r.x), w: Math.round(r.width), y: r.y } })`)
  const show = list => {
    const rows = Map.groupBy ? Map.groupBy(list, f => f.y) : list.reduce((m, f) => m.set(f.y, [...(m.get(f.y) ?? []), f]), new Map())
    ;[...rows.values()].forEach((r, i) => console.log(`  ${i + 1} 行目: ` + r.map(f => `左端 ${f.x} 幅 ${f.w}`).join(' / ')))
  }
  const overflow = () => page.evaluate(`document.documentElement.scrollWidth - document.documentElement.clientWidth`)

  await page.size(952)   // 本文の中身が 720px になる幅
  await page.open('index.html')
  console.log('検索条件を Grid で並べる(本文の幅 720px)')
  show(await fields())

  await page.evaluate(`document.querySelector('.conditions').style.display = 'flex';
    document.querySelector('.conditions').style.flexWrap = 'wrap';
    document.querySelectorAll('.conditions > div').forEach(e => { e.style.flex = '1 1 220px' }); 1`)
  console.log('同じものを Flexbox(flex: 1 1 220px)で並べる')
  show(await fields())

  await page.open('index.html')
  const show2 = async name => {
    const [nav, main] = await page.evaluate(`['nav', 'main'].map(s => Math.round(document.querySelector(s).getBoundingClientRect().width))`)
    console.log(`  ${name}: メニュー ${nav < 200 ? '200 より縮む' : nav} / 本文 ${main} / 画面からの横のはみ出し ${await overflow() > 0 ? 'あり' : 'なし'}`)
  }
  console.log('幅 1200px の表を入れたとき(画面の幅 952px)')
  await show2('Grid    200px minmax(0, 1fr)')
  await page.evaluate(`document.querySelector('.layout').style.gridTemplateColumns = '200px 1fr'; 1`)
  await show2('Grid    200px 1fr           ')
  await page.evaluate(`document.querySelector('.layout').style.display = 'flex';
    document.querySelector('nav').style.width = '200px'; document.querySelector('main').style.flex = '1'; 1`)
  await show2('Flexbox flex: 1             ')
  await page.evaluate(`document.querySelector('main').style.minWidth = '0'; 1`)
  await show2('Flexbox flex: 1 + min-width: 0')
})
