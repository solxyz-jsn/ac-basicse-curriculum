<script setup lang="ts">
// rest/01 全体像:したいことを、動詞の URL と、ものの名前の URL で書く。右は samples/rest の OrderController にある形
import { computed, ref } from 'vue'

const ops = [
  { b: '一覧を見る', v: ['GET', '/getOrderList'], r: ['GET', '/orders'], n: '「もの」の集まりには、複数形の名前を付ける。' },
  { b: '1 件を見る', v: ['GET', '/getOrderInfo?no=3'], r: ['GET', '/orders/3'], n: '集まりの後ろに番号を付けると、その 1 件になる。' },
  { b: '登録する', v: ['POST', '/registOrder'], r: ['POST', '/orders'], n: '集まりに、1 つ足す。番号は、サーバーが決める。' },
  { b: '取り消す', v: ['POST', '/orderCancelExec'], r: ['POST', '/orders/3/cancellation'], n: 'その受注の「取消」を作る。理由も一緒に送れる。' },
  { b: '絞り込む', v: ['POST', '/searchShippedOrder'], r: ['GET', '/orders?status=SHIPPED'], n: '同じ集まりを、条件を付けて見ているだけ。新しい URL は要らない。' }
]
const n = ref(0)
const o = computed(() => ops[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>したいこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="API でしたいこと">
        <button v-for="(x, i) in ops" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="動詞で作った URL と、ものの名前で作った URL の比較">
      <g v-for="(s, k) in [{ t: '動詞で作る', u: o.v, c: 'bad', m: '名前の付け方が、作る人ごとに違う' }, { t: 'ものの名前で作る', u: o.r, c: 'good', m: '/orders を知っていれば、推測できる' }]" :key="s.t">
        <text class="t-strong" x="20" :y="16 + k * 94">{{ s.t }}</text>
        <text class="t-sub t-end" x="660" :y="16 + k * 94">{{ s.m }}</text>
        <rect class="box" x="20" :y="30 + k * 94" width="90" height="48" rx="6" />
        <text class="t-mono t-mid" x="65" :y="54 + k * 94">{{ s.u[0] }}</text>
        <rect class="box" :class="s.c" x="120" :y="30 + k * 94" width="540" height="48" rx="6" />
        <text class="t-mono" :class="'t-' + s.c" x="138" :y="54 + k * 94">{{ s.u[1] }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ o.n }}</p>
  </div>
</template>
