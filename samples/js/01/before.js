// 動いているように見えるが、3 つの問題がある書き方
const rows = document.querySelector('#rows')

document.querySelector('#form').addEventListener('submit', event => {
  event.preventDefault()
  const product = document.querySelector('#product').value
  const amount = document.querySelector('#price').value * document.querySelector('#quantity').value

  // 問題 1: 入力された文字を、HTML として読み込ませている
  rows.insertAdjacentHTML('beforeend',
    `<tr><td>${product}</td><td class="amount">${amount}</td>
     <td><button type="button" class="delete">削除</button></td></tr>`)
  updateTotal()
})

// 問題 2: 今ある削除ボタンにだけ、処理を付けている
document.querySelectorAll('.delete').forEach(button => {
  button.addEventListener('click', () => {
    button.closest('tr').remove()
    updateTotal()
  })
})

function updateTotal() {
  // 問題 3: 画面から取った文字を、数値にせずに足している
  let total = 0
  rows.querySelectorAll('.amount').forEach(td => { total += td.textContent })
  document.querySelector('#total').textContent = total
}
