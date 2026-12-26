<script setup lang="ts">
// thymeleaf/04 全体像:同じ働きの書き方。samples/thymeleaf の 01 と 04 のテンプレートから
import { computed, ref } from 'vue'

const parts = [
  { b: '値を出す', jsp: ['<td><c:out value="${order.customer}"/></td>'], th: ['<td th:text="${order.customer()}">見本</td>'], n: 'c:out を使わずに ${order.customer} とだけ書くと、JSP では変換されない。ここがいちばん危ない違い。' },
  { b: '繰り返す', jsp: ['<c:forEach var="order" items="${orders}">', '  <tr>…</tr>', '</c:forEach>'], th: ['<tr th:each="order : ${orders}">…</tr>'], n: 'JSP は、繰り返すものをタグで囲む。Thymeleaf は、繰り返したいタグそのものに書く。' },
  { b: '分ける', jsp: ['<c:choose>', '  <c:when test="${empty orders}">…</c:when>', '  <c:otherwise>…</c:otherwise>', '</c:choose>'], th: ['<p th:if="${orders.isEmpty()}">…</p>', '<table th:unless="${orders.isEmpty()}">…'], n: 'c:if には else がないので、2 つに分けるときは c:choose を使う。empty は、null も、0 件も真になる。' },
  { b: 'リンク', jsp: ['<a href="<c:url value=\'/orders/${order.no}\'/>">'], th: ['<a th:href="@{/orders/{no}(no=${order.no()})}">'], n: 'どちらも、アプリの置き場所(/app など)を先頭に足してくれる。' },
  { b: '日付', jsp: ['<fmt:formatDate value="${order.orderDate}"', '                pattern="yyyy/MM/dd"/>'], th: ['<td th:text="${#temporals.format(', '    order.orderDate(), \'yyyy/MM/dd\')}">'], n: 'fmt:formatDate が受け取れるのは java.util.Date。LocalDate を渡すと、エラーになる。' }
]
const n = ref(0)
const p = computed(() => parts[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>すること</span>
      <div class="fx-seg" role="radiogroup" aria-label="画面ですること">
        <button v-for="(x, i) in parts" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 218" role="img" aria-label="同じ働きを、JSP と Thymeleaf で書いたもの">
      <text class="t-strong" x="20" y="14">JSP</text>
      <rect class="box" x="20" y="26" width="640" height="98" rx="6" />
      <text v-for="(l, i) in p.jsp" :key="i" class="t-mono" x="36" :y="(p.jsp.length === 1 ? 75 : p.jsp.length === 2 ? 63 : p.jsp.length === 3 ? 53 : 42) + i * 22" style="white-space: pre">{{ l }}</text>
      <text class="t-strong" x="20" y="144">Thymeleaf</text>
      <rect class="box accent" x="20" y="156" width="640" height="56" rx="6" />
      <text v-for="(l, i) in p.th" :key="i" class="t-mono" x="36" :y="(p.th.length === 1 ? 184 : 173) + i * 22" style="white-space: pre">{{ l }}</text>
    </svg>
    <p class="fx-note">{{ p.n }}</p>
  </div>
</template>
