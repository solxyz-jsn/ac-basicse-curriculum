// 型のない JavaScript。画面の入力欄の値は、数字に見えても文字
function total(order) {
  return order.price * order.qty + order.shipping
}
console.log(total({ price: 1000, qty: 2, shipping: 500 }))
console.log(total({ price: 1000, qty: 2, shipping: '500' }))   // 入力欄から取った
console.log(total({ price: 1000, quantity: 2, shipping: 500 })) // 名前の間違い
