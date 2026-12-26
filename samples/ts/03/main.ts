import { parseOrder, trust } from './api.ts'
import { row } from './screen.ts'

const good = '{"orderNo":"A001","customer":"青葉商事","orderedOn":"2026-12-01","amount":12000,"status":"RECEIVED"}'
const bad = '{"title":"受注が見つかりません","status":404,"code":"ORDER_NOT_FOUND"}'   // 失敗の返事

console.log(row(parseOrder(good)))
for (const f of [trust, parseOrder]) {
  try {
    console.log(f.name, row(f(bad)))
  } catch (e) {
    console.log(f.name, '→', (e as Error).message)
  }
}
