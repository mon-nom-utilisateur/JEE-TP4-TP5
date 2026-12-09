<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Messages flash : lus puis supprimés de la session (inclus dans list.jsp et panier.jsp) --%>
<c:if test="${not empty sessionScope.flash}">
  <p class="message message-ok"><c:out value="${sessionScope.flash}"/></p>
  <c:remove var="flash" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.flashErreur}">
  <p class="message message-erreur"><c:out value="${sessionScope.flashErreur}"/></p>
  <c:remove var="flashErreur" scope="session"/>
</c:if>
