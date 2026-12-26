// 2 人(A と B)が、別々の接続で SQL を打つ様子を再現する。run.sh から呼ぶ
// .steps の書き方:  行頭の「A:」「B:」がだれの操作か。「準備:」は、始める前に流す SQL。# はコメント(そのまま出す)
import { spawn } from 'node:child_process'
import { readFileSync } from 'node:fs'

const WAIT = 1500 // この時間で返事がなければ、相手を待っているとみなす
const sleep = (ms) => new Promise((r) => setTimeout(r, ms))
const clean = (s) => s
  .replace(/^--end\d+--\n/gm, '')
  .replace(/^psql:<stdin>:\d+: /gm, '')
  .replace(/Process \d+ waits for (\w+) on transaction \d+; blocked by process \d+\./g, 'Process … waits for $1 on transaction …; blocked by process ….')
  .replace(/tuple \(\d+,\d+\)/g, 'tuple (…)')

class Person {
  constructor(name) {
    this.name = name
    this.buffer = ''
    this.count = 0
    this.waiting = false
    this.p = spawn('docker', ['exec', '-i', 'db-lab', 'sh', '-c', 'psql -X -U app -d lab -f - 2>&1'])
    this.p.stdout.on('data', (d) => { this.buffer += d })
  }

  // 終わりの印が出るまで待つ。出なければ undefined
  async read(ms) {
    const mark = `--end${this.count}--\n`
    for (let t = 0; t < ms; t += 20) {
      const i = this.buffer.indexOf(mark)
      if (i >= 0) {
        const out = this.buffer.slice(0, i)
        this.buffer = this.buffer.slice(i + mark.length)
        return clean(out).trimEnd()
      }
      await sleep(20)
    }
  }

  async send(sql, ms) {
    this.count++
    this.p.stdin.write(`${sql}\n\\echo --end${this.count}--\n`)
    return this.read(ms)
  }
}

const indent = (s) => s.split('\n').map((l) => (l ? '     ' + l : l)).join('\n')
const people = { A: new Person('A'), B: new Person('B') }
const setup = []
let started = false

// 待っていた人の SQL が進んだら、その結果を出す
async function settle() {
  for (const p of Object.values(people)) {
    if (!p.waiting) continue
    const out = await p.read(300)
    if (out === undefined) continue
    p.waiting = false
    console.log(`${p.name} の待ちが終わった`)
    if (out) console.log(indent(out))
  }
}

for (const line of readFileSync(process.argv[2], 'utf8').split('\n')) {
  const m = line.match(/^(準備|A|B): (.*)$/)
  if (!m) {
    if (started || line.startsWith('#')) console.log(line)
    continue
  }
  if (m[1] === '準備') {
    setup.push(m[2])
    continue
  }
  if (!started) {
    started = true
    const out = await people.A.send(`\\set QUIET on\n${setup.join('\n')}\n\\set QUIET off`, 10000)
    if (out) console.log(out)
  }
  const p = people[m[1]]
  console.log(`${m[1]}: ${m[2]}`)
  const out = await p.send(m[2], WAIT)
  if (out === undefined) {
    p.waiting = true
    console.log('     (相手が終わるのを待っている)')
  } else if (out) {
    console.log(indent(out))
  }
  await settle()
}
for (const p of Object.values(people)) p.p.stdin.end()
