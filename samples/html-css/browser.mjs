// サンプルの確認に使う、小さなブラウザー操作の部品。Chrome を画面なしで起動し、パイプでつないで動かす。
// 追加のパッケージは要らない。Chrome の場所は CHROME で指定できる
import { spawn } from 'node:child_process'
import fs from 'node:fs'
import os from 'node:os'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const found = [process.env.CHROME, '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',
  '/usr/bin/google-chrome', '/usr/bin/chromium', '/usr/bin/chromium-browser'].find(p => p && fs.existsSync(p))
const sleep = ms => new Promise(r => setTimeout(r, ms))

export async function withPage(run) {
  if (!found) throw new Error('Chrome が見つからない。CHROME に実行ファイルの場所を指定する')
  const profile = fs.mkdtempSync(path.join(os.tmpdir(), 'html-css-'))
  const chrome = spawn(found, ['--headless=new', '--remote-debugging-pipe', '--no-first-run', '--lang=ja',
    ...(process.env.CI ? ['--no-sandbox'] : []), `--user-data-dir=${profile}`, 'about:blank'],
  { stdio: ['ignore', 'ignore', 'ignore', 'pipe', 'pipe'] })
  const waiting = new Map()
  let id = 0, rest = ''
  const logs = []
  chrome.stdio[4].on('data', d => {
    const parts = (rest + d).split('\0')
    rest = parts.pop()
    for (const p of parts) {
      const m = JSON.parse(p)
      if (m.method === 'Runtime.consoleAPICalled') logs.push(m.params.args.map(a => a.value ?? a.description).join(' '))
      if (m.method === 'Runtime.exceptionThrown') {
        const e = m.params.exceptionDetails
        logs.push('エラー: ' + (e.exception?.description ?? e.text).split('\n')[0])
      }
      if (!waiting.has(m.id)) continue
      const { ok, ng } = waiting.get(m.id)
      waiting.delete(m.id)
      m.error ? ng(new Error(m.error.message)) : ok(m.result)
    }
  })
  let sessionId
  const send = (method, params = {}) => new Promise((ok, ng) => {
    waiting.set(++id, { ok, ng })
    chrome.stdio[3].write(JSON.stringify({ id, method, params, sessionId }) + '\0')
  })
  try {
    const { targetInfos } = await send('Target.getTargets')
    const page = targetInfos.find(t => t.type === 'page')
    sessionId = (await send('Target.attachToTarget', { targetId: page.targetId, flatten: true })).sessionId
    await send('Runtime.enable')
    const evaluate = async expression => {
      const r = await send('Runtime.evaluate', { expression, returnByValue: true, awaitPromise: true })
      if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description ?? r.exceptionDetails.text)
      return r.result.value
    }
    const settle = async () => {
      for (let i = 0; i < 100; i++) {
        await sleep(50)
        try { if (await evaluate('document.readyState') === 'complete') return } catch { /* 画面の切り替え中 */ }
      }
    }
    const KEYS = { Tab: 9, Enter: 13, Escape: 27, Space: 32 }
    await run({
      evaluate,
      /** 画面の大きさを変える。mobile はスマートフォンとして振る舞う */
      size: (width, height = 900, mobile = false) =>
        send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 1, mobile }),
      /** 印刷のときの見た目にする */
      print: () => send('Emulation.setEmulatedMedia', { media: 'print' }),
      /** ファイルか、http で始まるアドレスを開く */
      open: async file => {
        await send('Page.navigate', { url: file.startsWith('http') ? file : pathToFileURL(path.resolve(file)).href })
        await settle()
      },
      /** コンソールに出た内容と、捕まえられなかったエラー。読むと空になる */
      logs: () => logs.splice(0),
      press: async key => {
        const base = { key: key === 'Space' ? ' ' : key, code: key, windowsVirtualKeyCode: KEYS[key] }
        const text = { Enter: '\r', Space: ' ' }[key]
        await send('Input.dispatchKeyEvent', { type: text ? 'keyDown' : 'rawKeyDown', text, ...base })
        await send('Input.dispatchKeyEvent', { type: 'keyUp', ...base })
        await settle()
      },
      type: text => send('Input.insertText', { text }),
      /** selector の真ん中をマウスで押す */
      click: async selector => {
        const { x, y } = await evaluate(`(() => { const r = document.querySelector(${JSON.stringify(selector)}).getBoundingClientRect(); return { x: r.x + r.width / 2, y: r.y + r.height / 2 } })()`)
        for (const type of ['mousePressed', 'mouseReleased'])
          await send('Input.dispatchMouseEvent', { type, x, y, button: 'left', clickCount: 1 })
        await settle()
      },
      /** 読み上げソフトに伝わる、操作できる部品の役割と名前 */
      names: async () => {
        const { nodes } = await send('Accessibility.getFullAXTree')
        const roles = ['textbox', 'combobox', 'radio', 'checkbox', 'button', 'link', 'Date', 'group']
        const byId = new Map(nodes.map(n => [n.nodeId, n]))
        const out = []
        // 画面に書いた順にたどる。日付の入力欄の中にある、ブラウザーが作った部品は数えない
        const walk = n => {
          if (!n.ignored && roles.includes(n.role?.value)) out.push(`${n.role.value}「${n.name?.value ?? ''}」`)
          if (n.role?.value !== 'Date') for (const c of n.childIds ?? []) if (byId.has(c)) walk(byId.get(c))
        }
        walk(nodes[0])
        return out
      },
      /** 送信後のアドレスの ? より後ろ。GET のフォームで、何が送られたかが分かる */
      sent: async () => decodeURIComponent(await evaluate('location.search.slice(1).replaceAll("+", " ")')) || '(送られていない)'
    })
  } finally {
    const gone = new Promise(r => chrome.once('exit', r))
    chrome.kill()
    await gone
    // Chrome が分けて動かしている仲間が、少し遅れて書き込むことがある。空になるまで、間を置いてくり返す
    for (let i = 1; ; i++) {
      try { fs.rmSync(profile, { recursive: true, force: true }); break } catch (e) {
        if (i === 25) throw e
        await sleep(200)
      }
    }
  }
}
