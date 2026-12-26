import { readFileSync } from 'node:fs'
import yaml from 'js-yaml'

const text = readFileSync(process.argv[2] ?? 'ci.yml', 'utf8')
const flow = yaml.load(text)
const on = flow.on ?? flow[true]
const events = typeof on === 'string' ? [on] : Array.isArray(on) ? on : Object.keys(on)
const jobs = Object.values(flow.jobs)
const steps = jobs.flatMap((j) => j.steps)
const production = jobs.filter((j) => JSON.stringify(j).includes('production'))
const ok = (b, s) => console.log(`${b ? '○' : '×'} ${s}`)

ok(events.includes('pull_request'), 'PR を出したときに動く')
ok(!steps.some((s) => /\|\| *(true|:|exit 0)/.test(s.run ?? '') || s['continue-on-error']), '失敗を、成功に見せていない')
ok(!/(password|secret|token)[\w-]*: *["']?(?!\$\{\{)[^\s"'$]/i.test(text), '秘密を、ファイルに書いていない')
ok(production.length > 0 && production.every((j) => j.needs), '本番は、テストが成功してから')
ok(production.length > 0 && production.every((j) => j.environment), '本番の前に、人の承認を置ける(environment)')
ok(!steps.some((s) => s.uses && !s.uses.startsWith('actions/') && !/@[0-9a-f]{40}$/.test(s.uses)), 'よその部品は、コミットの番号で固定している')
ok(!production.some((j) => j.steps.some((s) => /mvn /.test(s.run ?? ''))), '本番に入れるときに、作り直していない')
ok(!!flow.permissions, 'できることを絞っている(permissions)')
