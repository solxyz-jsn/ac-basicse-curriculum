// 追い越しと、サーバーのエラーを考えていない書き方
const list = document.querySelector('#orders')

document.querySelector('#search').addEventListener('submit', async event => {
  event.preventDefault()
  const response = await fetch('/api/orders?customer=' + document.querySelector('#customer').value)
  const orders = await response.json()
  list.innerHTML = orders.map(o => `<li>${o.no} ${o.customer}</li>`).join('')
})
