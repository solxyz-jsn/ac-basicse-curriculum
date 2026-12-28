// Academy に登録するサムネイル(1200×630)を作る。
// カリキュラムごとに 1 枚と、はじめに(roadmap)・環境の準備(setup)の 2 枚を docs/public/thumbnails/<id>.png に書き出す。
// 描画には手元の Chrome / Edge のヘッドレスモードを使う。見つからない場合は CHROME_PATH で実行ファイルを指定する。
//   npm run thumbnails                     すべて作り直す
//   npm run thumbnails -- java-basic setup  指定したものだけ作り直す
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { spawnSync } from 'node:child_process'
import { pathToFileURL } from 'node:url'
import matter from 'gray-matter'
import { DOCS, roadmap, THUMBNAIL_DIR, PAGE_THUMBNAILS } from './lib.mjs'

const WIDTH = 1200
const HEIGHT = 630
const LEVEL = { 1: '新人', 2: '若手', 3: '中堅' }
const KIND = { must: '必須', rec: '推奨', opt: '選択', legacy: '保守で必要' }

const BROWSERS = [
  process.env.CHROME_PATH,
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  'C:/Program Files/Microsoft/Edge/Application/msedge.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/usr/bin/google-chrome',
  '/usr/bin/chromium',
  '/usr/bin/chromium-browser',
  '/usr/bin/microsoft-edge',
]

const esc = s => String(s).replace(/[&<>"]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[c])

const nodeCount = roadmap.stages.reduce((a, s) => a + s.nodes.length, 0)
const items = [
  ...roadmap.stages.flatMap(s => s.nodes.map(n => ({
    id: n.id,
    label: `STAGE ${String(s.order).padStart(2, '0')}`,
    sub: s.title,
    title: n.title,
    tags: [`${LEVEL[n.level]}向け`, KIND[n.kind]],
  }))),
  ...PAGE_THUMBNAILS.map(id => {
    // frontmatter の title が「はじめに: 仕事を任されるまでの地図」のように見出しを含む場合は分ける
    const [head, rest] = String(matter.read(path.join(DOCS, `${id}.md`)).data.title).split(/:\s*/)
    return id === 'roadmap'
      ? { id, label: rest ? head : 'はじめに', title: rest ?? head, tags: [`全 ${nodeCount} カリキュラム`] }
      : { id, label: 'はじめに', title: head, tags: ['最初に 1 回だけ'] }
  }),
]

const html = item => `<!doctype html>
<html lang="ja"><head><meta charset="utf-8"><style>
* { box-sizing: border-box; margin: 0; padding: 0 }
html, body { width: ${WIDTH}px; height: ${HEIGHT}px; overflow: hidden }
body { font-family: 'Noto Sans JP', 'BIZ UDPGothic', 'Hiragino Sans', sans-serif; color: #111; background: #0B3D24; padding: 28px }
.in { height: 100%; padding: 46px 60px; display: flex; flex-direction: column; border-radius: 2px;
  background-color: #FBFAF5;
  background-image: linear-gradient(#e3e9e1 1px, transparent 1px), linear-gradient(90deg, #e3e9e1 1px, transparent 1px);
  background-size: 30px 30px; box-shadow: inset 0 0 0 8px #FBFAF5, inset 0 0 0 10px #0B3D24 }
.head { display: flex; justify-content: space-between; align-items: baseline }
.brand { font-size: 30px; font-weight: 800; letter-spacing: .02em }
.id { font-family: Consolas, Menlo, 'DejaVu Sans Mono', monospace; font-size: 24px; font-weight: 700 }
.mid { margin: auto 0 }
.sub { font-size: 26px; font-weight: 700; display: flex; align-items: center; gap: 14px }
.sub .label + .text { padding-left: 14px; border-left: 3px solid #111; line-height: 1 }
.title { margin-top: 10px; font-size: 84px; font-weight: 800; letter-spacing: .01em; line-height: 1.2; text-wrap: balance }
.title span { background: linear-gradient(transparent 70%, #A9D4B6 70%); box-decoration-break: clone; -webkit-box-decoration-break: clone }
.foot { display: flex; align-items: center; gap: 12px }
.tag { font-size: 22px; font-weight: 700; line-height: 1.4; padding: 2px 18px; border: 3px solid #111; border-radius: 4px; background: #fff }
.company { margin-left: auto; font-size: 26px; font-weight: 700; letter-spacing: .03em }
</style></head><body><div class="in">
<div class="head"><div class="brand">SOLXYZ Academy</div><div class="id">/${esc(item.id)}</div></div>
<div class="mid">
  <div class="sub"><span class="label">${esc(item.label)}</span>${item.sub ? `<span class="text">${esc(item.sub)}</span>` : ''}</div>
  <div class="title"><span>${esc(item.title)}</span></div>
</div>
<div class="foot">${item.tags.map(t => `<span class="tag">${esc(t)}</span>`).join('')}<span class="company">SOLXYZ Co., Ltd.</span></div>
</div><script>
// 長いタイトルは 2 行に収まるまで文字を小さくする
const t = document.querySelector('.title')
let size = parseFloat(getComputedStyle(t).fontSize)
while (size > 40 && (t.scrollHeight > size * 1.2 * 2 + 2 || t.scrollWidth > t.clientWidth)) t.style.fontSize = (size -= 2) + 'px'
</script></body></html>`

const browser = BROWSERS.find(b => b && fs.existsSync(b))
if (!browser) {
  console.error('Chrome / Edge が見つかりません。CHROME_PATH に実行ファイルのパスを指定してください。')
  process.exit(1)
}

const only = process.argv.slice(2)
const unknown = only.filter(id => !items.some(i => i.id === id))
if (unknown.length) {
  console.error(`存在しない id: ${unknown.join(', ')}`)
  process.exit(1)
}

const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'thumbnails-'))
fs.mkdirSync(THUMBNAIL_DIR, { recursive: true })
let failed = 0
try {
  for (const item of items.filter(i => !only.length || only.includes(i.id))) {
    const page = path.join(tmp, `${item.id}.html`)
    const out = path.join(THUMBNAIL_DIR, `${item.id}.png`)
    fs.writeFileSync(page, html(item))
    fs.rmSync(out, { force: true })
    spawnSync(browser, [
      '--headless=new', '--disable-gpu', '--hide-scrollbars', '--no-first-run',
      `--user-data-dir=${path.join(tmp, 'profile')}`,
      '--force-device-scale-factor=1', `--window-size=${WIDTH},${HEIGHT}`, '--virtual-time-budget=3000',
      `--screenshot=${out}`, pathToFileURL(page).href,
    ], { stdio: 'ignore' })
    if (fs.existsSync(out)) console.log(`ok    ${path.relative(DOCS, out)}`)
    else { failed++; console.error(`error ${item.id}: 画像を書き出せなかった`) }
  }
} finally {
  fs.rmSync(tmp, { recursive: true, force: true })
}
process.exit(failed ? 1 : 0)
