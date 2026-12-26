// GitHub Actions の動きをまねて、.yml の run: を手元で順に動かす。本物ではない
//   node run.mjs 設定.yml [--event push|pull_request] [--dir 動かすフォルダ]
// まねるもの: needs の順番、失敗したら後ろを飛ばす、if: で main への push だけに絞る、env
// まねないもの: uses:(部品)、secrets、並行に動くこと、毎回まっさらな機械で動くこと
import { spawnSync } from 'node:child_process'
import { readFileSync } from 'node:fs'
import yaml from 'js-yaml'

const args = process.argv.slice(2)
const opt = (name, value) => (args.includes(name) ? args[args.indexOf(name) + 1] : value)
const event = opt('--event', 'pull_request')
const dir = opt('--dir', '.')
const flow = yaml.load(readFileSync(args[0], 'utf8'))
const on = flow.on ?? flow[true]
const events = typeof on === 'string' ? [on] : Array.isArray(on) ? on : Object.keys(on)
console.log(`きっかけ: ${event}`)
if (!events.includes(event)) {
  console.log('  この設定では、動かない')
  process.exit(0)
}

const result = {}
let left = Object.entries(flow.jobs)
while (left.length) {
  const i = left.findIndex(([, j]) => [j.needs ?? []].flat().every((n) => n in result))
  if (i < 0) throw new Error('needs が輪になっている')
  const [[id, job]] = left.splice(i, 1)
  const ng = [job.needs ?? []].flat().filter((n) => result[n] !== '成功')
  const onlyMain = String(job.if ?? '').includes("github.ref == 'refs/heads/main'")
  if (ng.length) {
    result[id] = '飛ばした'
    console.log(`- ${id}: 飛ばした(${ng.join('、')} が成功していない)`)
    continue
  }
  if (onlyMain && event !== 'push') {
    result[id] = '飛ばした'
    console.log(`- ${id}: 飛ばした(main への push のときだけ)`)
    continue
  }
  result[id] = '成功'
  console.log(`- ${id}`)
  for (const step of job.steps) {
    if (!step.run) continue
    const name = step.name ?? step.run.trim().split('\n')[0]
    const r = spawnSync('bash', ['-e', '-o', 'pipefail', '-c', step.run], {
      cwd: dir, encoding: 'utf8', env: { ...process.env, JAVA_TOOL_OPTIONS: '-Duser.language=ja -Duser.country=JP', ...flow.env, ...job.env, ...step.env, GITHUB_REF: 'refs/heads/main' }
    })
    console.log(`    ${r.status === 0 ? '○' : '×'} ${name}${r.status === 0 ? '' : `(終了コード ${r.status})`}`)
    const lines = (r.stdout + r.stderr).split('\n').filter((l) => r.status === 0 ? l.startsWith('> ') : /^\[ERROR\] .*(\.java|ShippingFeeTest\.\S+:|\bHigh:|\bMedium:)/.test(l) || l.startsWith('> '))
    for (const l of [...new Set(lines.map((l) => l.replace(/^\[ERROR\] +/, '').replace(/^\S*\/src\//, 'src/').replace(/^> /, '')))].slice(0, 3)) console.log(`        ${l.slice(0, 160)}`)
    if (r.status !== 0) { result[id] = '失敗'; break }
  }
}
process.exitCode = Object.values(result).includes('失敗') ? 1 : 0
console.log(process.exitCode ? '結果: 失敗' : '結果: 成功')
