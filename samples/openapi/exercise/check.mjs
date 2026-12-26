import { load, operations, resolve, schemaOf, validate } from '../api/lib.mjs'
import { lint } from '../01/lint.mjs'

const spec = load(process.argv[2])
const ok = (b, s) => console.log((b ? '○ ' : '× ') + s)
const find = (p) => operations(spec).find((o) => o.method === 'get' && o.path === p)?.op
const list = find('/stocks'), one = find('/stocks/{code}')
const ng = lint(spec)
ok(!ng.length, '書き漏れがない')
ng.forEach((s) => console.log('    ' + s))
ok(list && one, '2 つの操作がある')
if (!list || !one) process.exit()

const stock = resolve(spec, schemaOf(spec, one.responses['200']))
const props = Object.values(stock.properties).map((p) => resolve(spec, p))
ok(props.some((p) => p.type === 'integer' && p.minimum === -9999 && p.maximum === 999999), '1 在庫の数の範囲に、マイナスがある')
ok(props.some((p) => new RegExp(p.pattern ?? '^$').test('P00001') && !new RegExp(p.pattern ?? '^$').test('P1')), '2 商品コードの形が決まっている')
ok(props.some((p) => p.enum?.length === 2), '3 状態の値が 2 つに決まっている')
ok(one.responses['404'] && list.responses['400'], '4 失敗の返事がある')
ok(props.some((p) => p.format === 'date-time'), '5 日時に、時差の付く形を使っている')
ok((list.parameters ?? []).some((p) => resolve(spec, p).schema.maximum === 100), '6 件数の上限がある')
ok(!props.some((p) => /備考|メモ/.test(p.description)), '7 備考を、外に渡していない')
let bad = 0, examples = 0
for (const { op } of operations(spec))
  for (const r of Object.values(op.responses)) {
    const c = Object.values(resolve(spec, r).content ?? {})[0]
    if (c?.example === undefined) bad++
    else { examples++; bad += validate(spec, c.schema, c.example).length }
  }
ok(!bad && examples, '例が全部にあり、書いた形に合っている')
