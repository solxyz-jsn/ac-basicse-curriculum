// AI を使う側(ホスト)。AI の代わりに、決まった順で道具を呼ぶ。AI は呼び出していない
import { Client } from '@modelcontextprotocol/sdk/client/index.js'
import { StdioClientTransport } from '@modelcontextprotocol/sdk/client/stdio.js'

// #region policy
// 使ってよい道具を、こちらで決める。サーバーの自己紹介(annotations)だけを信じない
const policy = { get_order: 'allow', cancel_order: 'ask' }

async function use(client, name, args, approve) {
  const rule = policy[name] ?? 'deny'
  const label = `${name}(${JSON.stringify(args)})`
  if (rule === 'deny') return log(label, '断った: 許可の一覧にない')
  if (rule === 'ask' && !approve(name, args)) return log(label, '断った: 人が承認しなかった')
  const result = await client.callTool({ name, arguments: args })
  return log(label, (result.isError ? '失敗: ' : '') + result.content[0].text.split('\n')[0])
}
// #endregion policy

function log(label, result) {
  console.log(`${label}\n  → ${result}`)
}

const client = new Client({ name: 'practice-host', version: '1.0.0' })
await client.connect(new StdioClientTransport({ command: process.execPath, args: ['server.mjs'] }))

console.log('== 道具の一覧')
for (const tool of (await client.listTools()).tools) console.log(`${tool.name}: ${tool.description}`)

console.log('== 調べる')
await use(client, 'get_order', { id: 'A1001' })
await use(client, 'get_order', { id: "A1' OR '1'='1" })
console.log('== メモの中に、命令が入っていた。AI が従ってしまったとする')
await use(client, 'get_order', { id: 'A1002' })
await use(client, 'cancel_order', { id: 'A1001' }, () => false)
await use(client, 'send_mail', { to: 'someone@example.com' })
console.log('== 人が頼んだ取り消しを、人が承認した')
await use(client, 'cancel_order', { id: 'A1002' }, () => true)
await use(client, 'get_order', { id: 'A1002' })
await client.close()
