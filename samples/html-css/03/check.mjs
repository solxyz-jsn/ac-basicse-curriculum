import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { withPage } from '../browser.mjs'

const look = page => page.evaluate(`(() => {
    const box = s => document.querySelector(s).getBoundingClientRect()
    const columns = new Set([...document.querySelectorAll('.conditions > div')].map(e => e.getBoundingClientRect().x)).size
    return '配置に使う幅 ' + document.documentElement.clientWidth
      + ' / メニューは' + (box('nav').width < box('body').width ? '左' : '上')
      + ' / 検索条件 ' + columns + ' 列 / 一覧は' + (getComputedStyle(document.querySelector('tr')).display === 'block' ? 'カード' : '表')
      + ' / 横のはみ出し' + (document.documentElement.scrollWidth - document.documentElement.clientWidth > 1 ? 'あり' : 'なし')
  })()`)

await withPage(async page => {
  for (const [width, mobile] of [[1280, false], [1024, false], [1023, false], [768, false], [767, false], [375, true]]) {
    await page.size(width, 900, mobile)
    await page.open('index.html')
    console.log(`画面の幅 ${width}: ${await look(page)}`)
  }

  await page.size(1280)
  await page.open('index.html')
  await page.print()
  console.log('印刷:', await page.evaluate(`['nav', '.conditions', 'table'].map(s => s + ' ' + (document.querySelector(s).offsetHeight ? '出る' : '消える')).join(' / ')`))
})

await withPage(async page => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'viewport-'))
  const file = path.join(dir, 'index.html')
  fs.writeFileSync(file, fs.readFileSync('index.html', 'utf8').replace(/.*name="viewport".*\n/, ''))
  await page.size(375, 900, true)
  await page.open(file)
  console.log(`スマートフォン(幅 375)で、viewport の指定がないとき: ${await look(page)}`)
  fs.rmSync(dir, { recursive: true })
})
