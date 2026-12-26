import { searchOrders } from './api.js'
import { validate } from './validate.js'

const $ = id => document.getElementById(id)
let current = null

$('search').addEventListener('submit', async event => {
  event.preventDefault()
  const condition = { customer: $('customer').value.trim(), from: $('from').value, to: $('to').value }

  const error = validate(condition)
  $('error').textContent = error
  if (error) return

  current?.abort()
  const controller = new AbortController()
  current = controller
  $('status').textContent = '検索しています'
  try {
    const orders = await searchOrders(condition, controller.signal)
    $('rows').replaceChildren(...orders.map(toRow))
    $('status').textContent = orders.length === 0 ? '条件に合う受注はありません' : `${orders.length} 件`
  } catch (e) {
    if (e.name === 'AbortError') return
    console.error(e)
    $('rows').replaceChildren()
    $('status').textContent = ''
    $('error').textContent = '検索できませんでした。時間をおいて、もう一度お試しください'
  }
})

function toRow(order) {
  const tr = document.createElement('tr')
  for (const text of [order.no, order.customer, order.orderedOn, order.amount.toLocaleString('ja-JP')]) {
    const td = document.createElement('td')
    td.textContent = text
    tr.append(td)
  }
  return tr
}
