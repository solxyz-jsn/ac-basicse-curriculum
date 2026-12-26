<script setup lang="ts">
// git/05 全体像:「コミットした」の意味が SVN と Git で違う
// Git の側は samples/git/05 の unpushed.sh で確かめたもの
import { computed, ref } from 'vue'

type C = 'svn' | 'git' | 'push'
const c = ref<C>('git')
const isGit = computed(() => c.value !== 'svn')
const shared = computed(() => c.value !== 'git')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実行したコマンド</span>
      <div class="fx-seg" role="radiogroup" aria-label="実行したコマンド">
        <button role="radio" :aria-checked="c === 'svn'" @click="c = 'svn'">svn commit</button>
        <button role="radio" :aria-checked="c === 'git'" @click="c = 'git'">git commit</button>
        <button role="radio" :aria-checked="c === 'push'" @click="c = 'push'">git commit と git push</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 220" role="img" aria-label="自分の PC、サーバー、同僚の PC のうち、変更がどこまで届いたか">
      <path class="line" :class="shared ? 'good' : 'dash'" d="M230 80 H 260" />
      <path class="line" :class="shared ? 'good' : 'dash'" d="M420 80 H 450" />
      <rect class="box accent" x="20" y="20" width="210" height="130" rx="8" />
      <text class="t-strong t-mid" x="125" y="38">自分の PC</text>
      <rect class="box good" x="36" y="54" width="178" height="32" rx="5" />
      <text class="t-mid" x="125" y="70">変更したファイル</text>
      <rect class="box" :class="isGit ? 'good' : ''" x="36" y="102" width="178" height="32" rx="5" />
      <text class="t-mid" x="125" y="118">{{ isGit ? '履歴(コミット済み)' : '履歴は持たない' }}</text>

      <rect class="box" :class="shared ? 'good' : ''" x="260" y="20" width="160" height="130" rx="8" />
      <text class="t-strong t-mid" x="340" y="38">サーバー</text>
      <text class="t-mid" :class="shared ? 't-good' : 't-sub'" x="340" y="80">{{ shared ? '変更が届いた' : '何も届いていない' }}</text>
      <text v-if="shared" class="t-sub t-mid" x="340" y="104">{{ isGit ? 'ID は 3641c04 など' : '番号は r123 など' }}</text>

      <rect class="box" x="450" y="20" width="210" height="130" rx="8" />
      <text class="t-strong t-mid" x="555" y="38">同僚の PC</text>
      <text class="t-mono t-mid" x="555" y="80">{{ isGit ? 'git pull' : 'svn update' }}</text>
      <text class="t-mid" :class="shared ? 't-good' : 't-bad'" x="555" y="106">{{ shared ? '変更を取り込める' : 'Already up to date.' }}</text>

      <rect class="box" :class="shared ? 'good' : 'bad'" x="20" y="168" width="640" height="38" rx="6" />
      <text class="t-mid" :class="shared ? 't-good' : 't-bad'" x="340" y="187">{{ shared ? 'PC が壊れても、変更はサーバーに残る' : 'PC が壊れたら、コミットした変更も失われる' }}</text>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'svn'">SVN のコミットは、その場でサーバーに送られる。通信できないとコミットできない。</template>
      <template v-else-if="c === 'git'">Git のコミットは、自分の PC の中の履歴に入るだけ。SVN の感覚で「コミットしました」と伝えても、同僚には届いていない。</template>
      <template v-else>push して初めて、SVN のコミットと同じ状態になる。</template>
    </p>
  </div>
</template>
