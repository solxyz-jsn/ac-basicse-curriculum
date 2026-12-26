import { withPage } from '../../html-css/browser.mjs'
import { start } from '../server.mjs'

const server = await start(0)
const sleep = ms => new Promise(r => setTimeout(r, ms))
await withPage(async page => {
  const screen = () => page.evaluate(`[...document.querySelectorAll('#rows tr')].filter(tr => tr.offsetHeight)
    .map(tr => [...tr.cells].slice(0, 3).map(td => td.textContent).join(' ') + (tr.className ? ' [' + tr.className + ']' : '')).join(' / ')
    + ' | ' + document.querySelector('#message').textContent`)
  const operate = async file => {
    const seen = []
    await page.open(`${server.url}/04/${file}`)
    await sleep(300); seen.push(await screen())
    for (const c of ['若松', 'エラー']) {
      await page.evaluate(`document.querySelector('#customer').value = '${c}'; document.querySelector('#search').requestSubmit()`)
      await sleep(300); seen.push(await screen())
    }
    await page.click('.hide'); seen.push(await screen())
    return seen
  }
  const before = await operate('old.html')
  const after = await operate('new.html')
  console.log('== 同じ操作をしたときの画面(開く、「若松」で検索、サーバーのエラー、「隠す」を押す)')
  before.forEach((s, i) => console.log(`${i + 1}. ${s}\n   new.js も同じ: ${s === after[i]}`))

  await page.open(`${server.url}/04/old.html`)
  await sleep(300)
  page.logs()
  const js = async code => {
    try { return await page.evaluate(`String(${code})`) } catch (e) { return '例外 ' + e.message.split('\n')[0] }
  }
  console.log('== $( ) が選んでいる数をたどる')
  for (const code of [`$('#rows')`, `$('#rows').find('tr')`, `$('#rows').find('tr').filter('.late')`,
    `$('#rows').find('tr').filter('.late').children('td:first-child')`]) console.log(`${code}: ${await js(code + '.length')} 個`)
  console.log('読み出しは最初の 1 個だけ  $("#rows tr").attr("class"):', await js(`$('#rows tr').attr('class')`))
  console.log('text() は全部をつなげる  .late の 1 列目:', await js(`$('.late').children('td:first-child').text()`))

  console.log('== 選んだものが 1 つもないとき')
  console.log(`$('#typo').hide():`, await js(`$('#typo').hide().length`), '個(エラーにならない)')
  console.log(`$('#typo').val():`, await js(`$('#typo').val()`))
  console.log(`document.querySelector('#typo').hidden = true:`, await js(`(document.querySelector('#typo').hidden = true)`))

  console.log('== data() は型を変える')
  await page.evaluate(`document.body.insertAdjacentHTML('beforeend', '<i id="d" data-a="100" data-b="0100" data-c="true"></i>')`)
  for (const k of ['a', 'b', 'c']) console.log(`data-${k}="${await js(`document.querySelector('#d').dataset.${k}`)}" → data(): ${await js(`typeof $('#d').data('${k}')`)} / dataset: ${await js(`typeof document.querySelector('#d').dataset.${k}`)}`)

  console.log('== return false の働き')
  const prevented = code => js(`(() => { const a = document.createElement('a'); a.href = '#x'; document.body.append(a); let up = false
    document.body.addEventListener('click', () => { up = true }, { once: true }); ${code}
    const e = new MouseEvent('click', { bubbles: true, cancelable: true }); a.dispatchEvent(e); a.remove()
    return '標準の動きを' + (e.defaultPrevented ? '止めた' : '止めない') + '、親へ' + (up ? '伝わる' : '伝わらない') })()`)
  console.log('jQuery の on      :', await prevented(`$(a).on('click', function () { return false })`))
  console.log('addEventListener  :', await prevented(`a.addEventListener('click', () => false)`))
})
server.stop()
