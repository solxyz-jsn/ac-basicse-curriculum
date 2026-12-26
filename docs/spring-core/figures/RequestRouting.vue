<script setup lang="ts">
// spring-core/04 全体像:リクエストから返事まで。値は samples/spring-core/04 の api.out と page.out
import { computed, ref } from 'vue'

const reqs = [
  { b: '一覧の API', req: 'GET /api/orders?customer=若松', body: '', m: 'OrderApiController#list', arg: 'customer = "若松"', ret: 'List<Order>(1 件)', conv: 'JSON に変える', res: '200', out: '[{"id":2,"customer":"若松工業",…}]', n: '? の後ろの値が、@RequestParam の引数になる。' },
  { b: '登録の API', req: 'POST /api/orders', body: '{"customer": "みなと文具", "quantity": 5}', m: 'OrderApiController#create', arg: 'request = OrderRequest[みなと文具, 5]', ret: 'ResponseEntity(201)', conv: 'JSON に変える', res: '201', out: 'Location: /api/orders/3', n: 'JSON の本文が、@RequestBody の record になる。番号と場所も、戻り値で決められる。' },
  { b: '画面', req: 'GET /orders?customer=青葉', body: '', m: 'OrderPageController#list', arg: 'customer = "青葉"、model', ret: '"orders/list"', conv: 'テンプレートで HTML を作る', res: '200', out: '<h1>受注一覧</h1><p>1 件</p>…', n: '@Controller の戻り値は、テンプレートの名前。表示する値は、model に入れて渡す。' },
  { b: '誤った番号', req: 'GET /api/orders/abc', body: '', m: '呼ばれない', arg: 'id = "abc" を long にできない', ret: '—', conv: 'エラーの返事を作る', res: '400', out: '{"status":400,"error":"Bad Request",…}', n: '引数を作る段階で失敗した。自分のコードには、正しい形の値だけが届く。' }
]
const n = ref(0)
const r = computed(() => reqs[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>リクエスト</span>
      <div class="fx-seg" role="radiogroup" aria-label="リクエストの種類">
        <button v-for="(x, i) in reqs" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 256" role="img" aria-label="DispatcherServlet が、リクエストを担当のメソッドに渡し、戻り値を返事に変える流れ">
      <rect class="box accent" x="20" y="6" width="640" height="44" rx="6" />
      <text class="t-mono" x="34" :y="r.body ? 20 : 28">{{ r.req }}</text>
      <text v-if="r.body" class="t-mono t-sub" x="34" y="38">{{ r.body }}</text>
      <path class="line" d="M340 54 V 70 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" x="20" y="76" width="640" height="110" rx="8" />
      <text class="t-sub" x="34" y="92">DispatcherServlet(Spring が用意したもの)</text>
      <rect class="box" :class="n === 3 ? 'bad' : ''" x="34" y="108" width="200" height="66" rx="5" />
      <text class="t-sub" x="44" y="124">1. 引数を作る</text>
      <foreignObject x="44" y="134" width="184" height="38"><div xmlns="http://www.w3.org/1999/xhtml" style="font-size: 12px; line-height: 1.4; overflow-wrap: anywhere">{{ r.arg }}</div></foreignObject>
      <path class="line" :class="n === 3 ? 'dash' : ''" d="M238 141 H 246 m -5 -4 l 5 4 l -5 4" />
      <rect class="box" :class="n === 3 ? '' : 'good'" :opacity="n === 3 ? 0.5 : 1" x="250" y="108" width="206" height="66" rx="5" />
      <text class="t-sub" x="260" y="124">2. 自分のメソッドを呼ぶ</text>
      <text class="t-mono" style="font-size: 12px" x="260" y="143">{{ r.m }}</text>
      <text class="t-sub" x="260" y="162">戻り値: {{ r.ret }}</text>
      <path class="line" d="M460 141 H 468 m -5 -4 l 5 4 l -5 4" />
      <rect class="box" x="472" y="108" width="176" height="66" rx="5" />
      <text class="t-sub" x="482" y="124">3. 返事に変える</text>
      <text class="t-sub" x="482" y="148">{{ r.conv }}</text>
      <path class="line" d="M340 190 V 204 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" :class="n === 3 ? 'bad' : 'good'" x="20" y="210" width="640" height="38" rx="6" />
      <text class="t-strong" :class="n === 3 ? 't-bad' : 't-good'" x="34" y="229">{{ r.res }}</text>
      <text class="t-mono" x="80" y="229">{{ r.out }}</text>
    </svg>
    <p class="fx-note">{{ r.n }}</p>
  </div>
</template>
