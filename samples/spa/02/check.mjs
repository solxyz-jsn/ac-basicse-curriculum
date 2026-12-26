import { withApp } from '../check.mjs'

await withApp(async (p) => {
  await p.go('/lab/02/')
  await p.wait('#one p', '3 件'); await p.wait('#copy p', '3 件')
  console.log('はじめ')
  console.log('  別々に持つ: ' + await p.text('#copy p'))
  await p.click('#copy button'); await p.wait('#copy p', '4 件')
  console.log('1 件登録した')
  console.log('  別々に持つ: ' + await p.text('#copy p'))
})
await withApp(async (p) => {
  await p.go('/lab/02/')
  await p.wait('#one p', '3 件')
  await p.click('#one button'); await p.wait('#one p', '4 件')
  console.log('  1 つを見る: ' + await p.text('#one p'))
})
