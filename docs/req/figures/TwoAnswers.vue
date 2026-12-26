<script setup lang="ts">
// req/01 全体像:samples/req/01/answers.csv
import { computed, ref } from 'vue'

const cases = [
  { b: '受け付ける期限', l: '営業課長「納品から 14 日以内」', lp: '返品規程 3 条', r: '営業担当「30 日たっていても受ける」', rp: '返品票 82 枚のうち 11 枚', q: '14 日を超えた返品を、システムは断るのか、特例として通すのか', n: '規程どおりに作ると、月に 11 件の返品が登録できない。現場は紙に戻る。' },
  { b: '1 か月の件数', l: '営業課長「50 件くらい」', lp: '裏付けなし(推測)', r: '経理「80 件前後」', rp: '赤伝 3 か月分', q: '差の 30 件は、課長の知らない返品か。だれが受けているのか', n: '件数の差は、性能だけの話ではない。課長を通らない流れが、別にあるしるしかもしれない。' },
  { b: '在庫に戻す判断', l: '営業課長「倉庫がやっている」', lp: '裏付けなし(推測)', r: '倉庫「営業の指示を待っている」', rp: '置き場に 40 箱', q: '戻すかどうかを、だれが、何を見て決めるか', n: 'お互いに、相手の仕事だと思っている。システムを作っても、だれも押さないボタンができる。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>聞いたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="ヒアリングの項目">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 172" role="img" aria-label="同じことを 2 人に聞いた答えと、次に決めること">
      <rect class="box" x="16" y="10" width="316" height="70" rx="8" />
      <text x="30" y="34">{{ c.l }}</text>
      <text class="t-sub" x="30" y="60">裏付け: {{ c.lp.replace('裏付けなし', 'なし') }}</text>
      <rect class="box" x="348" y="10" width="316" height="70" rx="8" />
      <text x="362" y="34">{{ c.r }}</text>
      <text class="t-sub" x="362" y="60">裏付け: {{ c.rp }}</text>
      <path class="line bad" d="M174 80 V 112 M 506 80 V 112" />
      <rect class="box bad" x="16" y="112" width="648" height="48" rx="8" />
      <text class="t-strong" x="30" y="136">決めること</text>
      <text x="120" y="136">{{ c.q }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
