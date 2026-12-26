<script setup lang="ts">
// git/02 全体像:Git は「分かれる前」と両者を比べ、片方だけが変えた行は自動で取り込む。両方が変えた行だけを人に聞く
// 結果は samples/git/02 の conflict.sh と silent.sh の出力
import { computed, ref } from 'vue'

type C = 'auto' | 'conflict' | 'silent'
const c = ref<C>('conflict')
const d = computed(() => ({
  auto: { base: 'of:無料は 5000 円以上', ours: 'of:無料は 3000 円以上', theirs: 'of:無料は 5000 円以上', oc: true, tc: false, r: 'of:無料は 3000 円以上', rc: 'good', st: '自動で取り込み、正しく動く',
    note: '片方だけが変えた行は、変えたほうを採用する。人に聞かれることはない。' },
  conflict: { base: '5000 円以上で無料、送料 500', ours: '5000 円以上で無料、送料 600', theirs: '3000 円以上で無料、送料 500', oc: true, tc: true, r: 'CONFLICT (content)', rc: 'accent', st: '人が決めるまで止まる',
    note: '同じ行を両方が変えた。どちらも意味のある変更なので、片方を選ぶのではなく「3000 円以上で無料、送料 600」と書き直す。' },
  silent: { base: 'of(total) がある', ours: 'of(total) を呼ぶ処理を追加', theirs: 'of を calc に改名', oc: true, tc: true, r: 'コンフリクトなし', rc: 'bad', st: 'コンパイルエラーになる',
    note: '変えた場所が違うので、Git は何も言わずにまとめる。しかし呼び出し先のメソッドはもうない。Git が見るのは行だけで、意味は見ていない。' }
}[c.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変更の重なり方</span>
      <div class="fx-seg" role="radiogroup" aria-label="変更の重なり方">
        <button role="radio" :aria-checked="c === 'auto'" @click="c = 'auto'">片方だけが変えた</button>
        <button role="radio" :aria-checked="c === 'conflict'" @click="c = 'conflict'">同じ行を両方が変えた</button>
        <button role="radio" :aria-checked="c === 'silent'" @click="c = 'silent'">別の場所で食い違う</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="分かれる前の内容、自分の変更、相手の変更と、マージした結果">
      <path class="line" d="M340 54 C 340 76, 160 64, 160 88 M340 54 C 340 76, 520 64, 520 88" />
      <path class="line" d="M160 136 C 160 160, 340 148, 340 174 M520 136 C 520 160, 340 148, 340 174" />
      <rect class="box" x="200" y="8" width="280" height="46" rx="6" />
      <text class="t-sub t-mid" x="340" y="21">分かれる前</text>
      <text class="t-mid" x="340" y="40">{{ d.base }}</text>
      <rect class="box" :class="d.oc ? 'accent' : ''" x="20" y="88" width="280" height="48" rx="6" />
      <text class="t-sub t-mid" x="160" y="102">自分(main){{ d.oc ? '' : ':変更なし' }}</text>
      <text class="t-mid" x="160" y="121">{{ d.ours }}</text>
      <rect class="box" :class="d.tc ? 'accent' : ''" x="380" y="88" width="280" height="48" rx="6" />
      <text class="t-sub t-mid" x="520" y="102">相手(ブランチ){{ d.tc ? '' : ':変更なし' }}</text>
      <text class="t-mid" x="520" y="121">{{ d.theirs }}</text>
      <rect class="box" :class="d.rc" x="140" y="174" width="400" height="52" rx="6" />
      <text class="t-strong t-mid" x="340" y="189">{{ d.r }}</text>
      <text class="t-sub t-mid" x="340" y="211">{{ d.st }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
