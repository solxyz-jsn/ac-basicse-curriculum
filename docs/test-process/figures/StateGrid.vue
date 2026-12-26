<script setup lang="ts">
// test-process/03:状態遷移表。行き先は samples/test-process/03/Main.java の NEXT と同じ
import { computed, ref } from 'vue'

const st = ['受付', '出荷済', '完了', '取消']
const ev = ['出荷する', '受け取る', '取り消す']
const next: Record<string, Record<string, string>> = {
  受付: { 出荷する: '出荷済', 取り消す: '取消' }, 出荷済: { 受け取る: '完了' }, 完了: {}, 取消: {}
}
const all = ref(false)
const cover = (s: string, e: string) => all.value || !!next[s][e]
const count = computed(() => st.flatMap(s => ev.map(e => cover(s, e))).filter(Boolean).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>試す範囲</span>
      <div class="fx-seg" role="radiogroup" aria-label="試す範囲">
        <button role="radio" :aria-checked="!all" @click="all = false">できる操作だけ</button>
        <button role="radio" :aria-checked="all" @click="all = true">すべてのマス</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 208" role="img" aria-label="受注の 4 つの状態と 3 つの操作の表で、テストしたマス">
      <text class="t-sub" x="20" y="18">今の状態</text>
      <text v-for="(e, j) in ev" :key="e" class="t-strong t-mid" :x="215 + j * 180" y="18">{{ e }}</text>
      <g v-for="(s, i) in st" :key="s">
        <text class="t-strong" x="20" :y="52 + i * 42">{{ s }}</text>
        <g v-for="(e, j) in ev" :key="e">
          <rect class="box" :class="cover(s, e) ? 'good' : s === '出荷済' && e === '取り消す' ? 'bad' : ''" :x="130 + j * 180" :y="34 + i * 42" width="170" height="36" rx="4" />
          <text class="t-mid" :class="cover(s, e) ? 't-good' : s === '出荷済' && e === '取り消す' ? 't-bad' : 't-sub'" :x="215 + j * 180" :y="52 + i * 42">{{ next[s][e] ? '→ ' + next[s][e] : 'できない' }}</text>
        </g>
      </g>
    </svg>
    <p class="fx-note">試したマスは 12 のうち {{ count }}。{{ all ? '「できない」ことも確かめた。画面のボタンを隠すだけでなく、サーバーでも断っているかを見る。' : '赤いマスは、試していない危険なところ。出荷した商品の受注が取り消せると、在庫と請求が合わなくなる。' }}</p>
  </div>
</template>
