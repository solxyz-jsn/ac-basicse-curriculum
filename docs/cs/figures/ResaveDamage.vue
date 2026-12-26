<script setup lang="ts">
// cs/02:読み違えただけなら直せる。読み違えたまま保存すると、元のバイトが失われる
// バイトは Java 21 で取った値(東 = 93 8C、U+FFFD = EF BF BD)
import { ref } from 'vue'

const saved = ref(false)
const after = ['EF', 'BF', 'BD', 'EF', 'BF', 'BD']
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>化けた画面を見た後に</span>
      <div class="fx-seg" role="radiogroup" aria-label="化けた画面を見た後にしたこと">
        <button role="radio" :aria-checked="!saved" @click="saved = false">保存せずに閉じた</button>
        <button role="radio" :aria-checked="saved" @click="saved = true">上書き保存した</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 166" role="img" aria-label="東という文字のバイトが、上書き保存の前後でどうなるか">
      <text class="t-sub" x="20" y="28">画面</text>
      <rect class="box" x="130" y="10" width="140" height="36" rx="5" />
      <text class="t-strong t-mid" x="200" y="28">� �</text>
      <text class="t-sub" x="290" y="28">MS932 の「東」を UTF-8 で開いた</text>
      <text class="t-sub" x="20" y="82">ファイル</text>
      <g v-for="(b, i) in saved ? after : ['93', '8C']" :key="b + i">
        <rect class="box" :class="saved ? 'bad' : 'good'" :x="130 + i * 74" y="64" width="66" height="36" rx="3" />
        <text class="t-mono t-mid" :x="163 + i * 74" y="82">{{ b }}</text>
      </g>
      <rect class="box" :class="saved ? 'bad' : 'good'" x="20" y="118" width="640" height="38" rx="6" />
      <text class="t-strong" :class="saved ? 't-bad' : 't-good'" x="34" y="137">{{ saved ? '93 8C は、どこにも残っていない。戻せない' : '93 8C のまま。MS932 で開き直せば「東」に戻る' }}</text>
    </svg>
    <p class="fx-note">{{ saved ? '「読めなかった」という印そのものが、文字として保存された。どの漢字も同じ印になるので、元が何だったか分からない。' : '化けて見えるのは、読み方だけの問題。ファイルは壊れていない。' }}</p>
  </div>
</template>
