// eラーニングサイトの iframe に埋め込まれたときの振る舞い。
// 親ページとのやり取りは postMessage のみ(プロトコルは DESIGN.md 参照)。
import type { Router } from 'vitepress'

const SOURCE = 'sier-curriculum'
// 親サイトのオリジン。ビルド時に VITE_PARENT_ORIGIN で指定する(未指定時は '*')
const PARENT_ORIGIN: string = import.meta.env.VITE_PARENT_ORIGIN || '*'

export const isEmbedded = () => {
  if (typeof window === 'undefined') return false
  const q = new URLSearchParams(location.search).get('embed')
  if (q === '1') return true
  if (q === '0') return false
  try { return window.self !== window.top } catch { return true }
}

// /<curriculum>/<lesson> を分解
export function where() {
  const base = import.meta.env.BASE_URL
  const rel = location.pathname.startsWith(base) ? location.pathname.slice(base.length) : location.pathname
  const [curriculum = '', lesson = ''] = rel.replace(/\.html$/, '').split('/').filter(Boolean)
  return { curriculum, lesson: lesson || 'index', path: location.pathname }
}

export function post(type: string, payload: Record<string, unknown> = {}) {
  if (!isEmbedded()) return
  window.parent.postMessage({ source: SOURCE, version: 1, type, ...where(), ...payload }, PARENT_ORIGIN)
}

export function initEmbed(router: Router) {
  if (!isEmbedded()) return
  document.documentElement.classList.add('embedded')

  // 高さを親に通知(親が iframe の高さを合わせられるように)
  let last = 0
  const ro = new ResizeObserver(() => {
    const h = document.documentElement.scrollHeight
    if (Math.abs(h - last) > 4) { last = h; post('resize', { height: h }) }
  })
  ro.observe(document.body)

  // 親からのテーマ指定を受け付ける
  window.addEventListener('message', e => {
    if (PARENT_ORIGIN !== '*' && e.origin !== PARENT_ORIGIN) return
    const d = e.data
    if (d?.target !== SOURCE) return
    if (d.type === 'theme') document.documentElement.classList.toggle('dark', d.value === 'dark')
  })

  // 親サイトはページ 1 枚を 1 コンテンツとして登録し、表示や受講記録をそのページに結びつける。
  // iframe の中でほかのページへ移ると親の表示とずれるので、同じページ内の移動だけを許す。
  // サイト内のリンクは VitePress のルーターが先に受け取って go() を呼ぶので、ここで取り消す
  const before = router.onBeforeRouteChange
  router.onBeforeRouteChange = async (to) => {
    if (new URL(to, location.href).pathname !== location.pathname) return false
    return before?.(to)
  }
  // ルーターが扱わないリンク(外部のサイト、target 付き、ページ以外のファイル)は、ブラウザの移動を止める
  window.addEventListener('click', e => {
    const a = e.target instanceof Element ? e.target.closest('a') : null
    const href = a?.getAttribute('href') ?? a?.getAttribute('xlink:href')
    if (!a || href == null) return
    const url = new URL(href, a.baseURI)
    if (url.origin === location.origin && url.pathname === location.pathname && url.search === location.search) return
    e.preventDefault()
    // 親の sandbox は新しいタブを開かせないので、外部のサイトは URL を写せるようにする
    if (url.origin !== location.origin) showExternal(url.href)
  }, true)

  const prev = router.onAfterRouteChange
  router.onAfterRouteChange = (to) => { prev?.(to); post('ready'); window.scrollTo(0, 0) }
  post('ready')
}

// 外部のサイトへのリンクを押したときの案内。Vue の外(body の直下)に置く
function showExternal(href: string) {
  document.querySelector('.embed-link')?.remove()
  const box = document.createElement('div')
  box.className = 'embed-link'
  box.setAttribute('role', 'dialog')
  box.setAttribute('aria-label', '外部のサイトへのリンク')
  box.innerHTML = `
    <p>この画面の中では、ほかのサイトを開けません。URL をコピーして、ブラウザの新しいタブで開いてください。</p>
    <div class="row">
      <input type="text" readonly aria-label="URL">
      <button type="button" data-act="copy">コピー</button>
      <button type="button" data-act="close" aria-label="閉じる">×</button>
    </div>
    <p class="done" role="status"></p>`
  const input = box.querySelector('input')!
  input.value = href
  const close = () => box.remove()
  box.addEventListener('keydown', e => { if (e.key === 'Escape') close() })
  box.addEventListener('click', e => {
    const act = (e.target as Element).closest('button')?.dataset.act
    if (act === 'close') return close()
    if (act !== 'copy') return
    input.select()
    // 親の iframe は clipboard-write を許していないので navigator.clipboard は使えない。選択範囲をコピーする
    const ok = document.execCommand('copy')
    box.querySelector('.done')!.textContent = ok ? 'コピーしました。' : 'コピーできませんでした。選択されている URL を Ctrl+C でコピーしてください。'
  })
  document.body.append(box)
  input.focus()
  input.select()
}
