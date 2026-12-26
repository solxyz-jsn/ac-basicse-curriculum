// #region order
type Order = {
  price: number
  qty: number
  shipping: number
}

function total(order: Order): number {
  return order.price * order.qty + order.shipping
}
// #endregion order
console.log(total({ price: 1000, qty: 2, shipping: 500 }))
console.log(total({ price: 1000, qty: 2, shipping: '500' }))
console.log(total({ price: 1000, quantity: 2, shipping: 500 }))
