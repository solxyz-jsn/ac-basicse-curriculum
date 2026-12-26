<script setup lang="ts">
// spring-data/05 全体像:1 万件の締め。SQL の回数は samples/spring-data/05/run.out。時間は、書いた人の手元で 1 回測った値
import { ref } from 'vue'

const bulk = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>書き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="更新の書き方">
        <button role="radio" :aria-checked="!bulk" @click="bulk = false">読んで、1 件ずつ変える</button>
        <button role="radio" :aria-checked="bulk" @click="bulk = true">SQL 1 つで変える</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 200" role="img" aria-label="アプリと DB の間を行き来するデータの量">
      <rect class="box" x="20" y="16" width="170" height="116" rx="8" />
      <text class="t-strong t-mid" x="105" y="36">アプリ</text>
      <text class="t-mid" :class="bulk ? 't-sub' : 't-bad'" x="105" y="72">{{ bulk ? '持つものはない' : '受注 10,000 個' }}</text>
      <text class="t-sub t-mid" x="105" y="98">{{ bulk ? '件数だけを受け取る' : '+ 読んだときの写し' }}</text>
      <rect class="box accent" x="490" y="16" width="170" height="116" rx="8" />
      <text class="t-strong t-mid" x="575" y="36">DB</text>
      <text class="t-mid" x="575" y="72">受注 10,000 行</text>
      <text class="t-sub t-mid" x="575" y="98">{{ bulk ? 'この中だけで変える' : '1 行ずつ、書き戻される' }}</text>
      <template v-if="!bulk">
        <path class="line bad" d="M484 54 H 198 m 8 -6 l -8 6 l 8 6" />
        <text class="t-bad t-mid halo" x="340" y="42">SELECT 1 回、10,000 行を運ぶ</text>
        <path class="line bad" d="M196 100 H 482 m -8 -6 l 8 6 l -8 6" />
        <text class="t-bad t-mid halo" x="340" y="88">UPDATE を 10,000 回</text>
      </template>
      <template v-else>
        <path class="line good" d="M196 60 H 482 m -8 -6 l 8 6 l -8 6" />
        <text class="t-good t-mid halo" x="340" y="48">UPDATE 1 回</text>
        <path class="line good" d="M484 100 H 198 m 8 -6 l -8 6 l 8 6" />
        <text class="t-good t-mid halo" x="340" y="88">「10,000 件変えました」</text>
      </template>
      <rect class="box" :class="bulk ? 'good' : 'bad'" x="20" y="150" width="640" height="40" rx="6" />
      <text class="t-strong" :class="bulk ? 't-good' : 't-bad'" x="36" y="170">{{ bulk ? 'SQL 1 回、約 0.02 秒' : 'SQL 10,001 回、約 1.9 秒' }}</text>
      <text class="t-sub t-end" x="644" y="170">同じ PC の中の DB で、1 回測った値</text>
    </svg>
    <p class="fx-note">{{ bulk ? '速いかわりに、楽観ロックの版も、業務の決まりの確認も、自分で SQL に書かなければならない。' : '1 件ごとに違う判断をするなら、この形でよい。全部を同じ値にするだけなら、運んだ意味がない。' }}</p>
  </div>
</template>
