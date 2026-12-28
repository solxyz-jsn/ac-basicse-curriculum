<script setup lang="ts">
// db-perf/03 全体像:samples/db-perf/03/stale.out
import { ref } from 'vue'

const fresh = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>50,000 件を取り込んだ後の統計</span>
      <div class="fx-seg" role="radiogroup" aria-label="統計の状態">
        <button role="radio" :aria-checked="!fresh" @click="fresh = false">古いまま</button>
        <button role="radio" :aria-checked="fresh" @click="fresh = true">取り直した</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="統計からの予想、選ばれた計画、実際に起きたこと">
      <rect class="box" :class="fresh ? 'good' : 'bad'" x="16" y="10" width="190" height="72" rx="8" />
      <text class="t-sub t-mid" x="111" y="28">予想した「取込済」の件数</text>
      <text class="t-strong t-mid" :class="fresh ? 't-good' : 't-bad'" x="111" y="56">{{ fresh ? '50,000 件' : '1 件' }}</text>
      <path class="line" d="M210 46 H 236 m -7 -5 l 7 5 l -7 5" />
      <rect class="box accent" x="244" y="10" width="190" height="72" rx="8" />
      <text class="t-sub t-mid" x="339" y="28">選んだ結合の方法</text>
      <text class="t-strong t-mid" x="339" y="56">{{ fresh ? 'Hash Join' : 'Nested Loop' }}</text>
      <path class="line" d="M438 46 H 464 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="fresh ? 'good' : 'bad'" x="472" y="10" width="192" height="72" rx="8" />
      <text class="t-sub t-mid" x="568" y="28">得意先を引いた回数</text>
      <text class="t-strong t-mid" :class="fresh ? 't-good' : 't-bad'" x="568" y="56">{{ fresh ? '1 回(全部まとめて)' : '50,000 回' }}</text>
      <text class="t-sub" x="16" y="110">読んだブロック</text>
      <rect class="box" :class="fresh ? 'good' : 'bad'" x="16" y="124" :width="fresh ? 3 : 560" height="28" rx="3" />
      <text class="t-strong" :x="fresh ? 28 : 586" y="138">{{ fresh ? '546' : '150,510' }}</text>
      <text class="t-sub" x="16" y="174">SQL もデータも索引も同じ。違うのは、DB が持っている予想だけ</text>
    </svg>
    <p class="fx-note">{{ fresh ? '50,000 件あると分かっていれば、得意先を全部読んで早見表を作るほうが安いと判断できる。' : '「1 件しかないはず」と思っているので、1 件ずつ引く方法を選んだ。実際には 50,000 回くり返すことになった。' }}</p>
  </div>
</template>
