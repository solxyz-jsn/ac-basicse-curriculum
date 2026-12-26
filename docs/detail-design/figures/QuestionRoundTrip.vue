<script setup lang="ts">
// detail-design/04 全体像:質問の書き方と、決まるまでのやり取り(例)
import { computed, ref } from 'vue'

const good = ref(false)
const talk = computed(() => good.value
  ? [
      { me: true, t: 'DD-05 の 2. 受注日の新しい順、同じ日は受注番号の大きい順でよいですか。12/10 までに必要です' },
      { me: false, t: 'はい、それでお願いします' }
    ]
  : [
      { me: true, t: '並び順がよく分からないのですが' },
      { me: false, t: 'どの画面の話ですか?' },
      { me: true, t: '受注の検索です' },
      { me: false, t: '新しい順と書いてありますよね?' },
      { me: true, t: 'はい。同じ日のときは、どうなりますか' },
      { me: false, t: 'ああ、それは受注番号の大きい順で' }
    ])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>聞き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="質問の聞き方">
        <button role="radio" :aria-checked="!good" @click="good = false">漠然と聞く</button>
        <button role="radio" :aria-checked="good" @click="good = true">案を添えて聞く</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 260" role="img" aria-label="質問してから決まるまでの、自分と設計担当のやり取り">
      <g v-for="(m, i) in talk" :key="good + '-' + i">
        <rect class="box" :class="m.me ? 'accent' : ''" :x="m.me ? 20 : (good ? 420 : 340)" :y="8 + i * 34" :width="good ? (m.me ? 620 : 240) : 320" height="28" rx="6" />
        <text :x="(m.me ? 20 : (good ? 420 : 340)) + 12" :y="22 + i * 34" style="font-size: 12.5px">{{ m.t }}</text>
      </g>
      <rect class="box" :class="good ? 'good' : 'bad'" x="20" y="220" width="640" height="34" rx="6" />
      <text class="t-strong" :class="good ? 't-good' : 't-bad'" x="36" y="237">{{ good ? '1 往復で決まる。相手は読んで「はい」と返すだけ' : '3 往復。相手の返事が半日ごとなら、決まるのは翌日以降' }}</text>
    </svg>
    <p class="fx-note">{{ good ? '場所、自分の理解、案、期限がそろっている。違っていても、相手は違う点だけを直せばよい。' : '途中の 4 通は、最初から書けたことばかり。相手の時間も 3 回止めている。' }}</p>
  </div>
</template>
