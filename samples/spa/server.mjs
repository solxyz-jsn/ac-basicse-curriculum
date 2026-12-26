// 練習用の API と、ビルドした画面(dist)を返すサーバー:node server.mjs(18099 番)
import fs from 'node:fs'
import http from 'node:http'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const HERE = path.dirname(fileURLToPath(import.meta.url))
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8' }
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))

/** fallback: アドレスに合うファイルがないとき、index.html を返すか */
export function start(port, { fallback = true, dist = path.join(HERE, 'dist') } = {}) {
  const orders = [
    { orderNo: 'A001', customer: '青葉商事', orderedOn: '2026-12-01', amount: 12000 },
    { orderNo: 'A002', customer: '若松工業', orderedOn: '2026-12-03', amount: 80000 },
    { orderNo: 'A003', customer: '青葉商事', orderedOn: '2026-12-10', amount: 50000 }
  ]
  const requests = []
  const server = http.createServer(async (req, res) => {
    const url = new URL(req.url, 'http://localhost')
    const json = (status, body) => {
      res.writeHead(status, { 'Content-Type': status < 400 ? 'application/json' : 'application/problem+json' })
      res.end(JSON.stringify(body))
    }
    if (url.pathname.startsWith('/api/')) requests.push(`${req.method} ${decodeURIComponent(url.pathname + url.search)}`)
    if (url.pathname === '/api/orders' && req.method === 'GET') {
      const name = url.searchParams.get('customer') ?? ''
      await sleep(name === '青' ? 500 : 50)          // 短い条件ほど、当たる数が多くて遅い、というつもり
      if (name === '障害') return json(500, { title: 'サーバーで問題が起きました', status: 500, code: 'INTERNAL' })
      return json(200, orders.filter((o) => o.customer.includes(name)))
    }
    if (url.pathname === '/api/orders' && req.method === 'POST') {
      let text = ''
      for await (const c of req) text += c
      const o = JSON.parse(text)
      await sleep(200)
      const errors = []
      if (!o.customer) errors.push({ field: 'customer', message: '顧客名を入れてください' })
      if (!Number.isInteger(o.amount) || o.amount < 1) errors.push({ field: 'amount', message: '1 以上の整数で入れてください' })
      if (errors.length) return json(400, { title: '入力に誤りがあります', status: 400, code: 'INVALID_INPUT', errors })
      const made = { orderNo: 'A' + String(orders.length + 1).padStart(3, '0'), ...o }
      orders.push(made)
      return json(201, made)
    }
    const one = /^\/api\/orders\/(\w+)$/.exec(url.pathname)
    if (one) {
      const hit = orders.find((o) => o.orderNo === one[1])
      return hit ? json(200, hit) : json(404, { title: '受注が見つかりません', status: 404, code: 'ORDER_NOT_FOUND' })
    }
    // #region fallback
    let file = path.join(dist, path.normalize(url.pathname))
    if (fs.existsSync(file) && fs.statSync(file).isDirectory()) file = path.join(file, 'index.html')
    if (!fs.existsSync(file) && fallback && !path.extname(file)) file = path.join(dist, 'index.html')
    if (!fs.existsSync(file)) return res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' }).end('404 そのファイルはない')
    // #endregion fallback
    res.writeHead(200, { 'Content-Type': TYPES[path.extname(file)] ?? 'application/octet-stream' })
    fs.createReadStream(file).pipe(res)
  })
  return new Promise((ok) => server.listen(port, '127.0.0.1', () => ok({
    base: `http://localhost:${server.address().port}`,
    requests: () => requests.splice(0),
    close: () => { server.closeAllConnections(); server.close() }
  })))
}

if (process.argv[1]?.endsWith('server.mjs')) {
  const { base } = await start(18099)
  console.log(`${base} で起動した。止めるときは Ctrl+C`)
}
