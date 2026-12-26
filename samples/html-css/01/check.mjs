import { withPage } from '../browser.mjs'

await withPage(async page => {
  for (const [file, label, button] of [
    ['before.html', '#customer-text', '#submit'],
    ['index.html', 'label[for=customer]', 'button[type=submit]']]) {
    console.log(`== ${file}`)
    await page.open(file)
    console.log('読み上げソフトに伝わる部品:')
    for (const n of await page.names()) console.log(`  ${n}`)

    await page.click(label)
    console.log('「得意先コード」の文字を押す → 入力欄に移る:', await page.evaluate('document.activeElement.id === "customer"'))

    await page.click(button)
    console.log('空のまま登録ボタンを押す → 送られた値:', await page.sent())

    await page.open(file)
    await page.evaluate(`document.querySelector('[name=orderedOn]').value = '2026-12-18'; document.querySelector('#customer').focus()`)
    await page.type('C001')
    await page.press('Enter')
    console.log('入力して Enter を押す → 送られた値:', await page.sent())
  }

  console.log('== send.html')
  await page.open('send.html')
  await page.click('button')
  console.log('送られた値:', await page.sent())
})
