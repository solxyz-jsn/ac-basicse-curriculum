// 練習用のサーバー。画面のファイルと、受注の API を返す。追加のパッケージは要らない
// 起動: node server.mjs(止めるときは Ctrl+C)。ポートは PORT で変えられる
import fs from 'node:fs'
import http from 'node:http'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const ROOT = path.dirname(fileURLToPath(import.meta.url))
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8' }
const ORDERS = [
  { no: 'A001', customer: '青葉商事', orderedOn: '2026-12-01', amount: 12000 },
  { no: 'A002', customer: '若松工業', orderedOn: '2026-12-03', amount: 80000 },
  { no: 'A003', customer: '青葉商事', orderedOn: '2026-12-10', amount: 50000 },
  { no: 'A004', customer: '港運輸<b>東</b>', orderedOn: '2026-12-15', amount: 30000 }  // 記号を含む名前
]
const sleep = ms => new Promise(r => setTimeout(r, ms))

const handle = async (req, res) => {
  const url = new URL(req.url, 'http://localhost')
  const json = (status, body) => {
    res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8' })
    res.end(JSON.stringify(body))
  }
  if (url.pathname === '/api/orders' && req.method === 'GET') {
    const customer = url.searchParams.get('customer') ?? ''
    // 「青葉」の検索だけ遅い。結果の追い越しを試すため
    await sleep(customer === '青葉' ? 600 : 100)
    if (customer === 'エラー') return json(500, { message: 'データベースに接続できません' })
    return json(200, ORDERS.filter(o => o.customer.includes(customer)
      && o.orderedOn >= (url.searchParams.get('from') || '0000') && o.orderedOn <= (url.searchParams.get('to') || '9999')))
  }
  if (url.pathname === '/api/orders' && req.method === 'POST') {
    let body = ''
    for await (const chunk of req) body += chunk
    let order
    try { order = JSON.parse(body) } catch { return json(400, { message: 'JSON として読めません' }) }
    if (!Number.isInteger(order.amount) || order.amount < 1) return json(400, { message: '金額は 1 以上の整数です' })
    return json(201, { no: 'A005', ...order })
  }
  const file = path.join(ROOT, path.normalize(decodeURIComponent(url.pathname)), url.pathname.endsWith('/') ? 'index.html' : '')
  if (!file.startsWith(ROOT) || !TYPES[path.extname(file)] || !fs.existsSync(file)) return json(404, { message: '見つかりません' })
  res.writeHead(200, { 'Content-Type': TYPES[path.extname(file)], 'Cache-Control': 'no-store' })
  res.end(fs.readFileSync(file))
}

export const start = port => new Promise((ok, ng) => {
  const server = http.createServer((req, res) => handle(req, res).catch(() => res.destroy()))
  server.once('error', ng)
  server.listen(port, '127.0.0.1', () => ok({ url: `http://localhost:${server.address().port}`, stop: () => { server.close(); server.closeAllConnections() } }))
})

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const { url } = await start(Number(process.env.PORT ?? 8080))
  console.log(`${url}/01/ から見られます`)
}
