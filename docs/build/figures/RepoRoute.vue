<script setup lang="ts">
// build/04 全体像:jar を取りに行く道は、settings.xml の mirror と proxy で決まる
// エラーの文は samples/build/04 と模擬サーバーで再現したもの(Maven 3.9.10)
import { computed, ref } from 'vue'

type C = 'direct' | 'closed' | 'proxy' | 'mirror'
const c = ref<C>('mirror')
const label: Record<C, string> = { direct: '自宅(設定なし)', closed: '閉域網(設定なし)', proxy: 'プロキシを設定', mirror: 'mirror を設定' }
const ok = computed(() => c.value !== 'closed')
const log: Record<C, string> = {
  direct: 'Downloading from central: https://repo.maven.apache.org/maven2/…',
  closed: 'Could not transfer artifact … from/to central (https://repo.maven.apache.org/…)',
  proxy: 'Downloading from central: https://repo.maven.apache.org/maven2/…',
  mirror: 'Downloading from internal: http://localhost:18081/…'
}
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>環境と settings.xml</span>
      <div class="fx-seg" role="radiogroup" aria-label="環境と settings.xml の設定">
        <button v-for="k in (['direct', 'closed', 'proxy', 'mirror'] as C[])" :key="k" role="radio" :aria-checked="c === k" @click="c = k">{{ label[k] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" aria-label="自分の PC の Maven から Maven Central までの経路。選んだ設定で、直接、プロキシ、社内リポジトリのどこを通るか">
      <rect class="box accent" x="20" y="66" width="140" height="68" rx="6" />
      <text class="t-strong t-mid" x="90" y="88">mvn</text>
      <text class="t-sub t-mid" x="90" y="110">~/.m2 になければ</text>
      <text class="t-sub t-mid" x="90" y="125">取りに行く</text>

      <rect class="box" :class="c === 'direct' ? 'good' : c === 'closed' ? 'bad' : c === 'proxy' ? 'good' : ''" x="520" y="66" width="140" height="68" rx="6" />
      <text class="t-strong t-mid" x="590" y="90">Maven Central</text>
      <text class="t-sub t-mid" x="590" y="112">インターネット</text>

      <template v-if="c !== 'direct'">
        <path class="line dash" d="M480 8 V 188" />
        <text class="t-sub t-end" x="472" y="14">社内ネットワーク</text>
        <text class="t-sub" x="488" y="14">社外</text>
      </template>

      <path v-if="c === 'direct'" class="line good" d="M160 100 H 520" />
      <template v-if="c === 'closed'">
        <path class="line bad" d="M160 100 H 474" />
        <path class="line bad" d="M466 90 L 486 110 M 486 90 L 466 110" />
      </template>

      <g v-if="c !== 'direct'" :opacity="c === 'proxy' ? 1 : 0.4">
        <rect class="box" :class="c === 'proxy' ? 'good' : ''" x="250" y="30" width="180" height="46" rx="6" />
        <text class="t-strong t-mid" x="340" y="45">プロキシ</text>
        <text class="t-sub t-mid" x="340" y="63">社外への通信を中継する</text>
      </g>
      <path v-if="c === 'proxy'" class="line good" d="M160 90 C 200 90, 210 53, 250 53 M430 53 C 480 53, 480 90, 520 90" />

      <g v-if="c !== 'direct'" :opacity="c === 'mirror' ? 1 : 0.4">
        <rect class="box" :class="c === 'mirror' ? 'good' : ''" x="250" y="126" width="180" height="46" rx="6" />
        <text class="t-strong t-mid" x="340" y="141">社内リポジトリ</text>
        <text class="t-sub t-mid" x="340" y="159">Nexus など。jar を保管する</text>
      </g>
      <path v-if="c === 'mirror'" class="line good" d="M160 112 C 200 112, 210 149, 250 149" />
      <template v-if="c === 'mirror'">
        <path class="line dash" d="M430 149 C 480 149, 480 112, 520 112" />
        <text class="t-sub halo" x="492" y="156">手元にない jar だけ取り寄せる</text>
      </template>

      <rect class="box" :class="ok ? 'good' : 'bad'" x="20" y="198" width="640" height="40" rx="6" />
      <text class="t-mono" :class="ok ? 't-good' : 't-bad'" x="34" y="218">{{ log[c] }}</text>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'direct'">設定がなければ、Maven は Maven Central へ直接取りに行く。自宅ではこれで動く。</template>
      <template v-else-if="c === 'closed'">社内から社外へ直接は出られないので、取りに行く途中で失敗する。コードも pom.xml も正しいのに、ビルドが通らない。</template>
      <template v-else-if="c === 'proxy'">proxy は「通り道」の設定。取りに行く先は Maven Central のまま、プロキシに中継してもらう。</template>
      <template v-else>mirror は「行き先」の置き換え。ログの取得元が central から internal に変わり、自分の PC は社外へ出ない。</template>
    </p>
  </div>
</template>
