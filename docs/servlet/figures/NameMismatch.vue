<script setup lang="ts">
// servlet/04 全体像:名前の先頭が違うだけで、Java にとっては無関係の別の型
// メッセージは samples/servlet/04/migrate.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'そのまま載せる', app: 'javax', jar: false, res: 'NoClassDefFoundError: javax/servlet/http/HttpServlet', ok: false, note: 'アプリは javax の HttpServlet を探すが、Tomcat 11 には jakarta のものしか入っていない。' },
  { b: '古い API も入れる', app: 'javax', jar: true, res: 'ClassCastException: … cannot be cast to class jakarta.servlet.Servlet', ok: false, note: '見つかるようにはなった。しかし、Tomcat が求める型ではないので受け取れない。jar を足しても解決しない。' },
  { b: '書き換える', app: 'jakarta', jar: false, res: 'hello', ok: true, note: 'import を書き換えてコンパイルし直すと動く。処理の中身は 1 行も変えていない。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>対応</span>
      <div class="fx-seg" role="radiogroup" aria-label="古いアプリへの対応">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="アプリが使う型の名前と、Tomcat 11 が求める型の名前が合うか">
      <text class="t-strong" x="20" y="14">アプリの HelloServlet</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="20" y="28" width="290" height="52" rx="6" />
      <text class="t-mono" x="34" y="45">extends</text>
      <text class="t-mono" :class="c.ok ? 't-good' : 't-bad'" x="34" y="65">{{ c.app }}.servlet.http.HttpServlet</text>
      <text class="t-strong" x="370" y="14">Tomcat 11 が受け取る型</text>
      <rect class="box" x="370" y="28" width="290" height="52" rx="6" />
      <text class="t-mono" x="384" y="54">jakarta.servlet.Servlet</text>
      <path class="line" :class="c.ok ? 'good' : 'bad dash'" d="M314 54 H 364" />
      <rect v-if="c.jar" class="box" x="20" y="92" width="290" height="32" rx="6" />
      <text v-if="c.jar" class="t-mono" x="34" y="108">javax.servlet-api-3.1.0.jar</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="20" y="138" width="640" height="40" rx="6" />
      <text class="t-mono" :class="c.ok ? 't-good' : 't-bad'" x="34" y="158">{{ c.res }}</text>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
