<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titrePage" value="Ventes"/>
<c:set var="menuActif" value="ventes"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Bonus</p>
    <h1>Historique des ventes</h1>
  </div>
  <a href="${ctx}/produits" class="bouton bouton-contour">Vendre depuis le catalogue</a>
</header>

<c:choose>
  <c:when test="${empty ventes}">
    <div class="vide">
      <p>Aucune vente pour l'instant.</p>
      <a href="${ctx}/produits">Aller au catalogue</a>
    </div>
  </c:when>
  <c:otherwise>
    <c:set var="totalGeneral" value="${0}"/>
    <div class="panneau sans-marge">
      <table class="liste">
        <thead>
          <tr>
            <th>Date</th><th>Produit</th><th class="nombre">Quantité</th>
            <th class="nombre">Prix unitaire</th><th class="nombre">Total</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach items="${ventes}" var="v">
            <c:set var="totalGeneral" value="${totalGeneral + v.total}"/>
            <tr>
              <td class="discret"><fmt:formatDate value="${v.date}" pattern="dd/MM/yyyy HH:mm"/></td>
              <td><span class="nom-produit"><c:out value="${v.nomProduit}"/></span></td>
              <td class="nombre">${v.quantite}</td>
              <td class="nombre"><fmt:formatNumber value="${v.prixUnitaire}" minFractionDigits="2" maxFractionDigits="2"/> MAD</td>
              <td class="nombre"><b><fmt:formatNumber value="${v.total}" minFractionDigits="2" maxFractionDigits="2"/> MAD</b></td>
            </tr>
          </c:forEach>
        </tbody>
        <tfoot>
          <tr>
            <td colspan="4" class="nombre"><b>Chiffre d'affaires</b></td>
            <td class="nombre"><b><fmt:formatNumber value="${totalGeneral}" minFractionDigits="2" maxFractionDigits="2"/> MAD</b></td>
          </tr>
        </tfoot>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<p><a href="${ctx}/dashboard" class="retour">&larr; Retour au tableau de bord</a></p>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
