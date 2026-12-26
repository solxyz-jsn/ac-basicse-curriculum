<script setup lang="ts">
// auth/03 全体像:確認と攻撃の対応。samples/auth/03/Main.java で、確認を 1 つずつ外して確かめた
import { computed, ref } from 'vue'

const checks = ['方式', '署名', '宛先', '期限']
const attacks = [
  { t: 'alg を none にし、名前を社長に', need: 0 },
  { t: '名前だけを、社長に書き換えた', need: 1 },
  { t: '勤怠システム宛てのもの', need: 2 },
  { t: '先月ログに残っていたもの', need: 3 }
]
const opts = ['全部確かめる', '方式を見ない', '署名を見ない', '宛先を見ない', '期限を見ない']
const notes = [
  '4 つとも止まる。どれか 1 つが万能なのではなく、それぞれが別の攻撃を止めている。',
  '「署名なし」と書いて送れば、鍵を知らなくても、だれにでもなれる。',
  '中身を書き換え放題になる。「読むだけ」の命令を使ったときに、こうなる。',
  '署名は本物なので、ほかの確認は全部通る。同じ会社のシステムが増えるほど、危なくなる。',
  '一度漏れたトークンが、ずっと使える。'
]
const n = ref(0)
const pass = computed(() => attacks.map(a => a.need === n.value - 1))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>受け取る側</span>
      <div class="fx-seg" role="radiogroup" aria-label="外す確認">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="4 つの攻撃と、4 つの確認のどれで止まるか">
      <text class="t-sub" x="20" y="14">送られてきたもの</text>
      <text v-for="(c, i) in checks" :key="c" class="t-mid" :class="n - 1 === i ? 't-sub' : 't-strong'" :x="316 + i * 66" y="14">{{ c }}</text>
      <text class="t-sub t-mid" x="606" y="14">結果</text>
      <g v-for="(a, r) in attacks" :key="a.t">
        <text x="20" :y="47 + r * 42" style="font-size: 13px">{{ a.t }}</text>
        <path class="line" :d="`M256 ${47 + r * 42} H ${pass[r] ? 556 : 288 + a.need * 66}`" :class="pass[r] ? 'bad' : ''" />
        <g v-for="(c, i) in checks" :key="c + r">
          <rect class="box" :class="n - 1 === i ? 'dash' : a.need === i ? 'good' : ''" :x="290 + i * 66" :y="32 + r * 42" width="52" height="30" rx="5" :opacity="n - 1 === i ? 0.35 : 1" />
          <text v-if="a.need === i && n - 1 !== i" class="t-good t-strong t-mid" :x="316 + i * 66" :y="47 + r * 42">止</text>
        </g>
        <rect class="box" :class="pass[r] ? 'bad' : 'good'" x="562" :y="32 + r * 42" width="88" height="30" rx="5" />
        <text class="t-mid t-strong" :class="pass[r] ? 't-bad' : 't-good'" x="606" :y="47 + r * 42">{{ pass[r] ? '通った' : '断った' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
