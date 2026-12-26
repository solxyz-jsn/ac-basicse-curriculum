// 書かなくても、型は決まっている。わざと違う値を入れて、決まった型を見る
const rate = 0.1
let customer = '青葉商事'
const amounts = [12000, 80000]
const big = amounts.filter((a) => a >= 50000)
const labels = amounts.map((a) => `${a} 円`)

customer = 100          // 文字と決まっている
const x: string = big   // number[] と分かっている
labels.push(500)        // string[] と分かっている
rate.toUpperCase()      // 数にはない操作
