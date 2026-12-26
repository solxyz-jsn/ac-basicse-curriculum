<script setup lang="ts">
// basic-design/04 全体像:聞き方と、返ってくる答え。題材は samples/basic-design/04/minutes.txt の D-12(取り消せる人)
import { computed, ref } from 'vue'

const asks = [
  { b: '確認してください', q: ['取消の画面について、', 'ご確認をお願いします。'], a: ['「見ておきます」', '(誤字の指摘が 2 つ)'], r: '何も決まっていない', c: 'bad', n: '何を確かめればよいかが、相手に任されている。目に付いたところだけが返ってくる。' },
  { b: 'どうしますか', q: ['取り消しは、だれが', 'できるようにしますか。'], a: ['「うーん、営業かな。', '部内で相談します」'], r: '持ち帰りになった', c: 'accent', n: '相手は、一から考えることになる。選ぶ材料も、期限もないので、後回しになる。' },
  { b: '案と影響を出す', q: ['案: 課長以上。営業担当も可に', 'すると、出荷後の取消が増えます。', '12/8 までに決めたいです。'], a: ['「課長以上で。ただ、', '担当から依頼できるように」'], r: 'その場で決まり、足りないものも見つかった', c: 'good', n: '案があると、「それだと困る」も出てくる。反対の意見をもらえることも、案を出す理由の 1 つ。' }
]
const n = ref(0)
const a = computed(() => asks[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>聞き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="顧客への聞き方">
        <button v-for="(x, i) in asks" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="聞いた文と、顧客の答え、結果">
      <text class="t-sub" x="20" y="14">開発側が聞いた</text>
      <rect class="box" x="20" y="26" width="306" height="90" rx="10" />
      <text v-for="(l, i) in a.q" :key="l" x="36" :y="46 + i * 25">{{ l }}</text>
      <path class="line" d="M332 71 H 348 m -7 -5 l 7 5 l -7 5" />
      <text class="t-sub" x="354" y="14">顧客の答え</text>
      <rect class="box" :class="a.c" x="354" y="26" width="306" height="90" rx="10" />
      <text v-for="(l, i) in a.a" :key="l" :class="'t-' + a.c" x="370" :y="58 + i * 25">{{ l }}</text>
      <rect class="box" :class="a.c" x="20" y="132" width="640" height="38" rx="6" />
      <text class="t-strong" :class="'t-' + a.c" x="36" y="151">{{ a.r }}</text>
    </svg>
    <p class="fx-note">{{ a.n }}</p>
  </div>
</template>
