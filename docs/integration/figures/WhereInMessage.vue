<script setup lang="ts">
// integration/03 全体像:同じ問い合わせの、書いてある場所。文字は samples/integration/03/Main.java で送っているもの
import { computed, ref } from 'vue'

const asks = [
  { b: 'どの商品か', rest: [0], soap: [2], n: 'REST は URL に、SOAP は XML の中に書く。SOAP の URL は、どの商品でも同じ。' },
  { b: '何をしたいか', rest: [0], soap: [1], n: 'REST は GET という方法で伝える。SOAP はいつも POST なので、命令の名前を中に書く。' },
  { b: '答え', rest: [2], soap: [4], n: 'SOAP の ns2 は略し方。相手の都合で ns3 にも変わる。文字の並びで探してはいけない。' },
  { b: '失敗したか', rest: [1], soap: [3], n: 'REST は 404 で「ない」と分かる。SOAP 1.1 は、商品がないときも 500。理由は中の Fault を読む。' }
]
const rest = ['GET /stocks/P001', '200(ないときは 404)', '{"quantity":10}']
const soap = ['POST /soap', '<st:GetStock>', '<st:Code>P001</st:Code>', '200(失敗は、どれも 500 と Fault)', '<ns2:Quantity>10</ns2:Quantity>']
const n = ref(0)
const a = computed(() => asks[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>知りたいこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="知りたいこと">
        <button v-for="(x, i) in asks" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="REST と SOAP の、送るものと返ってくるもの">
      <text class="t-strong" x="90" y="12">REST</text>
      <text class="t-strong" x="350" y="12">SOAP</text>
      <text class="t-sub" x="20" y="42">送る</text>
      <text class="t-sub" x="20" y="150">返る</text>
      <g v-for="(t, i) in rest" :key="t">
        <rect class="box" :class="a.rest.includes(i) ? 'accent' : ''" x="90" :y="[26, 134, 168][i]" width="230" height="30" rx="4" />
        <text class="t-mono" :class="a.rest.includes(i) ? 't-accent' : ''" style="font-size: 13px" x="102" :y="[41, 149, 183][i]">{{ t }}</text>
      </g>
      <g v-for="(t, i) in soap" :key="t">
        <rect class="box" :class="a.soap.includes(i) ? 'accent' : ''" x="350" :y="[26, 60, 94, 134, 168][i]" width="310" height="30" rx="4" />
        <text class="t-mono" :class="a.soap.includes(i) ? 't-accent' : ''" style="font-size: 13px" x="362" :y="[41, 75, 109, 149, 183][i]">{{ t }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ a.n }}</p>
  </div>
</template>
