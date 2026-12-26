<script setup lang="ts">
// build/01 全体像:mvn で指定したフェーズまで、手前の工程がすべて順に動く
// 動くプラグインと成果物は samples/build/01 で mvn を実行して確かめたもの(Maven 3.9.10)
import { ref } from 'vue'

const phases = [
  { name: 'compile', plugin: 'compiler:compile', out: 'target/classes', desc: '本体の .java を .class にする' },
  { name: 'test', plugin: 'surefire:test', out: 'target/surefire-reports', desc: 'テストをコンパイルして動かす' },
  { name: 'package', plugin: 'jar:jar', out: 'target/order-app-1.0.0.jar', desc: '.class を jar にまとめる' },
  { name: 'install', plugin: 'install:install', out: '~/.m2/repository/…', desc: '自分の PC の保管場所に置く' }
]
const sel = ref(2)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実行するコマンド</span>
      <div class="fx-seg" role="radiogroup" aria-label="実行するコマンド">
        <button v-for="(p, i) in phases" :key="p.name" role="radio" :aria-checked="sel === i" @click="sel = i">mvn {{ p.name }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="compile、test、package、install の順に並んだ工程のうち、指定したコマンドで動く工程と、できるファイル">
      <text class="t-sub" x="20" y="14">フェーズ(上から順に動く)</text>
      <text class="t-sub" x="170" y="14">働くプラグイン</text>
      <text class="t-sub" x="440" y="14">できるもの</text>
      <g v-for="(p, i) in phases" :key="p.name" :opacity="i <= sel ? 1 : 0.4">
        <path v-if="i > 0" class="line" :class="i <= sel ? 'good' : 'dash'" :d="`M70 ${i * 52 + 14} v 10`" />
        <rect class="box" :class="i === sel ? 'accent' : i < sel ? 'good' : ''" x="20" :y="24 + i * 52" width="640" height="42" rx="6" />
        <text class="t-strong" x="32" :y="45 + i * 52">{{ p.name }}</text>
        <text class="t-mono" x="170" :y="37 + i * 52">{{ p.plugin }}</text>
        <text class="t-sub" x="170" :y="54 + i * 52">{{ p.desc }}</text>
        <text class="t-mono" x="440" :y="45 + i * 52">{{ i <= sel ? p.out : '動かない' }}</text>
      </g>
    </svg>
    <p class="fx-note">
      <code>mvn {{ phases[sel].name }}</code> は
      <template v-if="sel === 0">コンパイルだけを行う。テストは動かず、jar もできない。</template>
      <template v-else>手前の {{ phases.slice(0, sel).map(p => p.name).join('、') }} も順に動かす。途中で失敗すると、そこで止まって後の工程は動かない。</template>
    </p>
  </div>
</template>
