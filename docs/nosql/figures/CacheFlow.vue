<script setup lang="ts">
// nosql/01 全体像:samples/nosql/01/cache.out
import { computed, ref } from 'vue'

const cases = [
  { b: '1 回目', cache: 'なし', db: '1200', show: '1200', from: 'db', c: 'good', n: 'キャッシュにないので、DB から読んで置く。1 回目は、キャッシュがないときより少しだけ遅い。' },
  { b: '2 回目', cache: '1200', db: '1200', show: '1200', from: 'cache', c: 'good', n: 'DB には行かない。60 秒の間、何人が来ても DB の仕事は増えない。' },
  { b: 'DB だけを変えた', cache: '1200', db: '980', show: '1200', from: 'cache', c: 'bad', n: '値下げしたのに、画面には古い値段が出る。期限が切れるまで、最大 60 秒続く。これで困るかどうかは、業務が決める。' },
  { b: 'キャッシュも消した', cache: 'なし', db: '980', show: '980', from: 'db', c: 'good', n: '変えた人が、キャッシュを消す。次に読む人が、新しい値を置く。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>商品の値段を読む</span>
      <div class="fx-seg" role="radiogroup" aria-label="値段を読む場面">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="画面、キャッシュ、DB のそれぞれが持つ値">
      <rect class="box" :class="c.c" x="16" y="30" width="150" height="70" rx="8" />
      <text class="t-sub t-mid" x="91" y="50">画面に出る値段</text>
      <text class="t-strong t-mid" x="91" y="78">{{ c.show }}</text>
      <rect class="box" :class="c.cache === 'なし' ? '' : c.cache === c.db ? 'accent' : 'bad'" x="266" y="30" width="150" height="70" rx="8" />
      <text class="t-sub t-mid" x="341" y="50">Redis(60 秒)</text>
      <text class="t-strong t-mid" x="341" y="78">{{ c.cache }}</text>
      <rect class="box" x="514" y="30" width="150" height="70" rx="8" />
      <text class="t-sub t-mid" x="589" y="50">DB(正しい値)</text>
      <text class="t-strong t-mid" x="589" y="78">{{ c.db }}</text>
      <path class="line" d="M258 65 H 176 m 7 -5 l -7 5 l 7 5" />
      <path v-if="c.from === 'db'" class="line" d="M506 65 H 426 m 7 -5 l -7 5 l 7 5" />
      <text v-else class="t-sub t-mid" x="465" y="65">行かない</text>
      <text class="t-strong" :class="c.c === 'bad' ? 't-bad' : 't-good'" x="16" y="130">{{ c.c === 'bad' ? '画面と DB が違う' : '画面と DB が同じ' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
