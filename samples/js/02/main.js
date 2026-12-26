const statusLine = document.querySelector('#status')
const list = document.querySelector('#orders')
let current = null  // 今動いている検索

document.querySelector('#search').addEventListener('submit', event => {
  event.preventDefault()
  search(document.querySelector('#customer').value)
})

async function search(customer) {
  current?.abort()  // 前の検索が終わっていなければ、やめる
  const controller = new AbortController()
  current = controller

  statusLine.textContent = '検索しています'
  try {
    const orders = await fetchOrders(customer, controller.signal)
    show(orders)
    statusLine.textContent = `${orders.length} 件`
  } catch (error) {
    if (error.name === 'AbortError') return  // 自分でやめたものは、失敗ではない
    console.error(error)
    list.replaceChildren()
    statusLine.textContent = '検索できませんでした。時間をおいて、もう一度お試しください'
  }
}

async function fetchOrders(customer, signal) {
  const query = new URLSearchParams({ customer })  // 記号や日本語を、正しく変換する
  const response = await fetch(`/api/orders?${query}`, { signal })
  if (!response.ok) {  // 404 や 500 は、自分で調べないとエラーにならない
    throw new Error(`受注の検索に失敗: ${response.status}`)
  }
  return response.json()
}

function show(orders) {
  list.replaceChildren(...orders.map(o => {
    const li = document.createElement('li')
    li.textContent = `${o.no} ${o.customer} ${o.amount.toLocaleString('ja-JP')} 円`
    return li
  }))
}
