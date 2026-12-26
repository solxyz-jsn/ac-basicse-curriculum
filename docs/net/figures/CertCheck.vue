<script setup lang="ts">
// net/05 全体像:https で接続すると、証明書の 3 点が確かめられる
// メッセージは samples/net/05/Main.java の出力(Java 21)
import { computed, ref } from 'vue'

type C = 'ok' | 'expired' | 'name' | 'ca'
const c = ref<C>('ok')
const d = computed(() => ({
  ok: { date: '今日は期限内', name: 'localhost', ca: 'internal-ca', bad: -1, msg: '200', note: '3 点とも正しければ、相手が本物だと確かめたうえで、暗号化した通信を始める。' },
  expired: { date: '2025-04-01 で終了', name: 'localhost', ca: 'internal-ca', bad: 0, msg: 'PKIX path validation failed: … validity check failed', note: '昨日まで動いていたのに、ある日突然つながらなくなる。期限は前もって分かるので、防げる障害。' },
  name: { date: '今日は期限内', name: 'order.example.com', ca: 'internal-ca', bad: 1, msg: 'No subject alternative DNS name matching localhost found.', note: 'つないだ名前と、証明書に書かれた名前が違う。IP アドレスや別名で接続したときに起きやすい。' },
  ca: { date: '今日は期限内', name: 'localhost', ca: 'unknown-ca', bad: 2, msg: 'PKIX path building failed: … unable to find valid certification path', note: '発行した認証局を、接続する側が知らない。社内の認証局や、中間証明書の入れ忘れでよく起きる。' }
}[c.value]))
const items = computed(() => [
  { q: '期限の中か', v: d.value.date }, { q: 'つないだ名前と同じか', v: d.value.name }, { q: '知っている認証局の署名か', v: d.value.ca }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>サーバーの証明書</span>
      <div class="fx-seg" role="radiogroup" aria-label="サーバーの証明書の状態">
        <button role="radio" :aria-checked="c === 'ok'" @click="c = 'ok'">正しい</button>
        <button role="radio" :aria-checked="c === 'expired'" @click="c = 'expired'">期限切れ</button>
        <button role="radio" :aria-checked="c === 'name'" @click="c = 'name'">名前の違い</button>
        <button role="radio" :aria-checked="c === 'ca'" @click="c = 'ca'">知らない認証局</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="https://localhost/ に接続したとき、サーバー証明書の期限、名前、認証局を確かめた結果">
      <text class="t-mono" x="20" y="14">https://localhost/ に接続し、受け取った証明書を確かめる</text>
      <g v-for="(it, i) in items" :key="it.q">
        <rect class="box" :class="d.bad === i ? 'bad' : 'good'" :x="20 + i * 218" y="30" width="204" height="94" rx="6" />
        <text class="t-strong t-mid" :x="122 + i * 218" y="50">{{ it.q }}</text>
        <text class="t-mono t-mid" :x="122 + i * 218" y="78">{{ it.v }}</text>
        <text class="t-strong t-mid" :class="d.bad === i ? 't-bad' : 't-good'" :x="122 + i * 218" y="106">{{ d.bad === i ? '合わない' : '合う' }}</text>
      </g>
      <rect class="box" :class="d.bad < 0 ? 'good' : 'bad'" x="20" y="140" width="640" height="40" rx="6" />
      <text class="t-mono" :class="d.bad < 0 ? 't-good' : 't-bad'" x="34" y="160">{{ d.msg }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
