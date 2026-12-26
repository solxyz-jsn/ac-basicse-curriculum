const form = document.querySelector('#form')
const rows = document.querySelector('#rows')

form.addEventListener('submit', event => {
  event.preventDefault()  // 画面の送信(読み込み直し)を止める

  const product = document.querySelector('#product').value.trim()
  const price = toPositiveInt(document.querySelector('#price').value)
  const quantity = toPositiveInt(document.querySelector('#quantity').value)

  const message = product === '' ? '商品名を入力してください'
    : price === null ? '単価は 1 以上の整数で入力してください'
    : quantity === null ? '数量は 1 以上の整数で入力してください'
    : ''
  document.querySelector('#error').textContent = message
  if (message) return

  addRow(product, price * quantity)
  updateTotal()
  form.reset()
  document.querySelector('#product').focus()
})

// 削除ボタンではなく、親の tbody で 1 回だけ受ける。あとから足した行でも動く
rows.addEventListener('click', event => {
  const button = event.target.closest('.delete')
  if (!button) return
  button.closest('tr').remove()
  updateTotal()
})

/** 1 以上の整数なら数値にして返す。そうでなければ null */
function toPositiveInt(text) {
  return /^[1-9][0-9]{0,8}$/.test(text.trim()) ? Number(text) : null
}

function addRow(product, amount) {
  const tr = document.createElement('tr')
  const name = document.createElement('td')
  name.textContent = product  // 文字として入れる。タグが含まれていても、働かない
  const cell = document.createElement('td')
  cell.className = 'amount'
  cell.textContent = String(amount)
  const action = document.createElement('td')
  const button = document.createElement('button')
  button.type = 'button'
  button.className = 'delete'
  button.textContent = '削除'
  action.append(button)
  tr.append(name, cell, action)
  rows.append(tr)
}

function updateTotal() {
  const amounts = [...rows.querySelectorAll('.amount')].map(td => Number(td.textContent))
  document.querySelector('#total').textContent = String(amounts.reduce((sum, a) => sum + a, 0))
}
