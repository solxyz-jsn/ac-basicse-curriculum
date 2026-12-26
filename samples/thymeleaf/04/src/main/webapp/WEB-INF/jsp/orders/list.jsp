<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>受注一覧</title>
</head>
<body>
  <h1>受注一覧</h1>
  <c:choose>
    <c:when test="${empty orders}">
      <p>条件に合う受注はありません</p>
    </c:when>
    <c:otherwise>
      <table>
        <c:forEach var="order" items="${orders}">
          <tr>
            <td><a href="<c:url value='/orders/${order.no}'/>"><c:out value="${order.no}"/></a></td>
            <td><c:out value="${order.customer}"/></td>
            <td><fmt:formatDate value="${order.orderDate}" pattern="yyyy/MM/dd"/></td>
            <td><fmt:formatNumber value="${order.amount}"/> 円</td>
          </tr>
        </c:forEach>
      </table>
    </c:otherwise>
  </c:choose>
</body>
</html>
