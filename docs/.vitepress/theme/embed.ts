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

  const prev = router.onAfterRouteChange
  router.onAfterRouteChange = (to) => { prev?.(to); post('ready'); window.scrollTo(0, 0) }
  post('ready')
}
