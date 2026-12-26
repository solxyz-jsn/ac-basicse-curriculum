<script setup lang="ts">
// linux/05:cd が失敗した後、スクリプトが続くか止まるか
// 結果は samples/linux/05/stop-on-error.sh の出力
import { ref } from 'vue'

const safe = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>先頭の指定</span>
      <div class="fx-seg" role="radiogroup" aria-label="スクリプトの先頭の指定">
        <button role="radio" :aria-checked="!safe" @click="safe = false">なし</button>
        <button role="radio" :aria-checked="safe" @click="safe = true">set -euo pipefail</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="cd に失敗した後の、rm の実行と、report フォルダに残るファイル">
      <rect class="box bad" x="20" y="12" width="330" height="32" rx="4" />
      <text class="t-mono" x="32" y="28">cd /var/log/odrer   ← 打ち間違いで失敗</text>
      <g :opacity="safe ? 0.4 : 1">
        <rect class="box" :class="safe ? '' : 'bad'" x="20" y="56" width="330" height="32" rx="4" />
        <text class="t-mono" x="32" y="72">rm -f *.log{{ safe ? '   ← 動かない' : '   ← 今いる場所で動く' }}</text>
        <rect class="box" x="20" y="100" width="330" height="32" rx="4" />
        <text class="t-mono" x="32" y="116">echo "消しました"{{ safe ? '   ← 動かない' : '' }}</text>
      </g>
      <rect class="box" x="390" y="12" width="270" height="76" rx="6" />
      <text class="t-sub" x="404" y="28">~/report(今いる場所)</text>
      <text class="t-mono" :class="safe ? 't-good' : 't-bad'" x="404" y="50">daily.log    {{ safe ? '残る' : '消えた' }}</text>
      <text class="t-mono" :class="safe ? 't-good' : 't-bad'" x="404" y="70">monthly.log  {{ safe ? '残る' : '消えた' }}</text>
      <rect class="box" :class="safe ? 'good' : 'bad'" x="390" y="100" width="270" height="32" rx="6" />
      <text class="t-strong" :class="safe ? 't-good' : 't-bad'" x="404" y="116">終了コード {{ safe ? '1(失敗と分かる)' : '0(成功に見える)' }}</text>
    </svg>
    <p class="fx-note">{{ safe ? '失敗したところで止まり、終了コードも失敗になる。監視や呼び出し元が、失敗に気づける。' : 'シェルは、途中のコマンドが失敗しても次へ進む。最後の echo が成功したので、全体も成功として扱われる。' }}</p>
  </div>
</template>
