import { withTax } from './tax.js'
import { format } from './money.js'

const amount = document.querySelector('#amount')
const result = document.querySelector('#result')

function update() {
  const value = Number(amount.value)
  result.textContent = Number.isSafeInteger(value) && value >= 0 ? format(withTax(value)) : '—'
}

amount.addEventListener('input', update)
update()
