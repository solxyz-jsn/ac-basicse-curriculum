// 在庫の API と、ビルドした画面を返すサーバー:node server.mjs(18100 番)
import fs from 'node:fs'
import http from 'node:http'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const DIST = path.join(path.dirname(fileURLToPath(import.meta.url)), 'dist')
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8' }

export function start(port) {
  const stocks = [
    { code: 'P00001', name: '六角ねじ', quantity: 120 },
    { code: 'P00002', name: '平ねじ', quantity: 40 },
    { code: 'P00003', name: '座金', quantity: 300 }
  ]
  const requests = []
  const server = http.createServer(async (req, res) => {
    const url = new URL(req.url, 'http://localhost')
    const json = (status, body) => { res.writeHead(status, { 'Content-Type': 'application/json' }); res.end(JSON.stringify(body)) }
    if (url.pathname === '/api/stocks') {
      requests.push(req.method)
      if (req.method === 'GET') {
        const name = url.searchParams.get('name') ?? ''
        await new Promise((r) => setTimeout(r, name === 'ね' ? 500 : 30))
        if (name === '障害') return json(500, { title: 'サーバーで問題が起きました' })
        return json(200, stocks.filter((s) => s.name.includes(name)))
      }
      let text = ''
      for await (const c of req) text += c
      const s = JSON.parse(text)
      await new Promise((r) => setTimeout(r, 200))
      const errors = []
      if (!/^P\d{5}$/.test(s.code)) errors.push({ field: 'code', message: 'P と数字 5 桁で入れてください' })
      if (!s.name) errors.push({ field: 'name', message: '名前を入れてください' })
      if (!Number.isInteger(s.quantity)) errors.push({ field: 'quantity', message: '整数で入れてください' })
      if (errors.length) return json(400, { title: '入力に誤りがあります', errors })
      if (stocks.some((x) => x.code === s.code)) return json(409, { title: 'その商品コードは、もう使われています' })
      stocks.push(s)
      return json(201, s)
    }
    let file = path.join(DIST, path.normalize(url.pathname))
    if (!path.extname(file)) file = path.join(DIST, 'index.html')
    if (!fs.existsSync(file)) return res.writeHead(404).end()
    res.writeHead(200, { 'Content-Type': TYPES[path.extname(file)] ?? 'application/octet-stream' })
    fs.createReadStream(file).pipe(res)
  })
  return new Promise((ok) => server.listen(port, '127.0.0.1', () => ok({
    base: `http://localhost:${server.address().port}`, requests: () => requests.splice(0), close: () => { server.closeAllConnections(); server.close() }
  })))
}
if (process.argv[1]?.endsWith('server.mjs')) console.log((await start(18100)).base + ' で起動した')
