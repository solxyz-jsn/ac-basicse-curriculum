const LIMIT = '2026-12-05'
const rows = document.querySelector('#rows')
const message = document.querySelector('#message')

async function load(customer) {
  let orders
  try {
    const response = await fetch(`/api/orders?${new URLSearchParams({ customer })}`)
    if (!response.ok) {  // $.ajax と違い、自分で調べる
      message.textContent = `検索できませんでした(${response.status})`
      return
    }
    orders = await response.json()
  } catch {
    message.textContent = '検索できませんでした(0)'  // つながらないとき、$.ajax の status は 0
    return
  }
  rows.replaceChildren(...orders.map(createRow))
  message.textContent = `${orders.length} 件`
}

function createRow(order) {
  const tr = document.createElement('tr')
  tr.dataset.no = order.no
  tr.classList.toggle('late', order.orderedOn < LIMIT)
  for (const text of [order.no, order.customer, order.orderedOn]) {
    const td = document.createElement('td')
    td.textContent = text
    tr.append(td)
  }
  tr.insertAdjacentHTML('beforeend', '<td><a href="#" class="hide">隠す</a></td>')
  return tr
}

document.querySelector('#search').addEventListener('submit', event => {
  event.preventDefault()
  load(document.querySelector('#customer').value)
})

rows.addEventListener('click', event => {
  const link = event.target.closest('.hide')
  if (!link) return
  event.preventDefault()
  const tr = link.closest('tr')
  tr.hidden = true
  message.textContent = `${tr.dataset.no} を隠しました`
})

load('')
