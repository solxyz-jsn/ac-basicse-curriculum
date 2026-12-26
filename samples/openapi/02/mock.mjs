// 仕様書に書いた例を、そのまま返すサーバー:node mock.mjs [ポート]
// 本物がなくても、画面を作り始められる
import http from 'node:http'
import { load, operations, resolve } from '../api/lib.mjs'

const spec = load(new URL('../api/order.yaml', import.meta.url))

// #region mock
export const server = http.createServer((req, res) => {
  const { pathname } = new URL(req.url, 'http://localhost')
  const hit = operations(spec).find(({ method, path }) =>
    method === req.method.toLowerCase() && new RegExp('^' + path.replace(/\{\w+\}/g, '[^/]+') + '$').test(pathname))
  if (!hit) return res.writeHead(404).end()
  // どの返事が欲しいかを、呼ぶ側が選べる。Prefer: code=404
  const want = /code=(\d+)/.exec(req.headers.prefer ?? '')?.[1] ?? Object.keys(hit.op.responses)[0]
  const [type, body] = Object.entries(resolve(spec, hit.op.responses[want]).content)[0]
  res.writeHead(Number(want), { 'Content-Type': type }).end(JSON.stringify(body.example))
})
// #endregion mock

if (process.argv[1]?.endsWith('mock.mjs')) server.listen(process.argv[2] ?? 18098, () => console.log('起動した'))
