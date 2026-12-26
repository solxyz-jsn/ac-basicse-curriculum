// 部品の一覧と、脆弱性の情報を突き合わせる。OWASP Dependency-Check の役目をまねる、教材用の小さな道具
// 脆弱性の範囲は、OSV(https://osv.dev)で 2026 年 12 月に確かめた値。4 件だけなので、実際の調査には使えない
//   node match.mjs [見送りの一覧.json] [今日の日付]
import { existsSync, readFileSync } from 'node:fs'

const read = (f) => JSON.parse(readFileSync(new URL(f, import.meta.url), 'utf8'))
const today = process.argv[3] ?? '2026-12-26'
const skip = process.argv[2] && existsSync(new URL(process.argv[2], import.meta.url)) ? read(process.argv[2]) : []

// #region range
/** 版の番号を、数字として比べる。文字として比べると、1.9 が 1.10 より大きくなる */
function compare(a, b) {
  const x = a.split('.').map(Number), y = b.split('.').map(Number)
  for (let i = 0; i < Math.max(x.length, y.length); i++) {
    const d = (x[i] ?? 0) - (y[i] ?? 0)
    if (d) return d
  }
  return 0
}
/** はじめの版以上で、直った版より前か */
const inside = (v, [from, fixed]) => compare(v, from) >= 0 && compare(v, fixed) < 0
// #endregion range

let ng = 0
for (const lib of read('./old-system.json')) {
  const name = lib.name.split(':')[1]
  const hit = read('./advisories.json').find((a) => a.name === lib.name && a.ranges.some((r) => inside(lib.version, r)))
  if (!hit) {
    console.log(`○ ${name} ${lib.version}: 当たるものがない`)
    continue
  }
  const s = skip.find((x) => x.id === hit.id)
  if (s && today <= s.until) {
    console.log(`△ ${name} ${lib.version}: ${hit.id} は ${s.until} まで見送り(${s.reason})`)
    continue
  }
  ng++
  const fixed = hit.ranges.find((r) => inside(lib.version, r))[1]
  console.log(`× ${name} ${lib.version}: ${hit.id} ${hit.what}`)
  console.log(`    直った版 ${fixed}。使い方: ${lib.used}。外からの文字が届く: ${lib.input ? 'はい' : 'いいえ'}${s ? `。見送りの期限 ${s.until} を過ぎた` : ''}`)
}
console.log(`${ng} 件が残っている`)
process.exitCode = ng ? 1 : 0
