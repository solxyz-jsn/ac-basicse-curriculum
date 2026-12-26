<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ page import="java.util.List, com.example.orders.Order" %>
<%
  // 昔の書き方。JSP の中に Java を書く
  List<Order> orders = (List<Order>) request.getAttribute("orders");
  int total = 0;
%>
<ul>
<% for (Order order : orders) {
     total += order.getAmount(); %>
  <li><%= order.getNo() %>: <%= order.getAmount() %> 円</li>
<% } %>
</ul>
<p>合計 <%= total %> 円</p>
