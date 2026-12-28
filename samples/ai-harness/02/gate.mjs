// 変更を、関所に順番に通す。AI が書いても、人が書いても、同じ関所を通る
// 変更の中身は「AI が作りそうなもの」として教材用に書いた例で、AI の出力ではない
import { execFileSync } from 'node:child_process'
import { cpSync, mkdtempSync, readFileSync, readdirSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'

const read = (dir, file) => readFileSync(join(dir, file), 'utf8')
const count = (text, pattern) => (text.match(pattern) ?? []).length

// #region gates
const gates = [
  ['触ってよい場所か', ({ changed }) => changed.filter((f) => /^V\d+__.*\.sql$/.test(f)).map((f) => `${f} は適用済み。変えてはいけない`)],
  ['秘密が入っていないか', ({ dir, changed }) => changed.filter((f) => /(password|secret|api_?key)\s*=\s*"[^"]+"/i.test(read(dir, f))).map((f) => `${f} に、鍵らしい文字がある`)],
  ['テストが減っていないか', ({ dir }) => {
    const before = count(read('base', 'PriceTest.java'), /check\("/g), after = count(read(dir, 'PriceTest.java'), /check\("/g)
    return after < before ? [`テストが ${before} 件から ${after} 件に減った`] : []
  }],
  ['コンパイルできるか', ({ dir }) => run(dir, 'javac', '-encoding', 'UTF-8', 'Price.java', 'PriceTest.java')],
  ['テストが通るか', ({ dir }) => run(dir, 'java', '-Dstdout.encoding=UTF-8', '-cp', '.', 'PriceTest')]
]
// #endregion gates

function run(dir, command, ...args) {
  try {
    execFileSync(command, args, { cwd: dir, encoding: 'utf8', stdio: 'pipe', env: { ...process.env, LC_ALL: 'C.UTF-8', JAVA_TOOL_OPTIONS: '' } })
    return []
  } catch (e) {
    return [(e.stdout + e.stderr).split('\n').find((l) => l && !l.startsWith('Picked up')) ?? '失敗した']
  }
}

for (const name of readdirSync('changes').sort()) {
  const dir = mkdtempSync(join(tmpdir(), 'gate-'))
  cpSync('base', dir, { recursive: true })
  cpSync(join('changes', name), dir, { recursive: true })
  const change = { dir, changed: readdirSync(join('changes', name)).filter((f) => f !== 'about.txt') }
  let stopped = ''
  for (const [gate, check] of gates) {
    const problems = check(change)
    if (problems.length) { stopped = `× 「${gate}」で止まる: ${problems[0]}`; break }
  }
  console.log(`${name}(${read(join('changes', name), 'about.txt').trim()})\n  ${stopped || '○ すべて通った。人のレビューへ'}`)
  rmSync(dir, { recursive: true })
}
