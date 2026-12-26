// 画面を開かずに、計算だけを確かめる。実行: node --test
import assert from 'node:assert/strict'
import { test } from 'node:test'
import { withTax } from './tax.js'

test('1 円未満は切り捨てる', () => {
  assert.equal(withTax(1999), 2198)
  assert.equal(withTax(9), 9)
  assert.equal(withTax(0), 0)
})
