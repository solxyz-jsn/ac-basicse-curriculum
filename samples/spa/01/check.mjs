import { withApp } from '../check.mjs'

await withApp(async (p) => {
  await p.go('/lab/01/')
  for (const [id, title] of [['#bad', '渡されたものを、子が書き換える'], ['#good', '子は、変えたいことを伝える']]) {
    console.log(`# ${title}`)
    await p.fill(`${id} input`, '99')
    console.log(`99 と入力した(保存はまだ)→ ${await p.text(id + ' p')}`)
    await p.click(`${id} button`)
    console.log(`保存を押した → ${await p.text(id + ' p')}`)
  }
  await p.go('/orders')
  await p.wait('table', 'A003')
  console.log('# 部品を組み合わせた一覧の画面')
  console.log(await p.text('tbody tr'))
})
