<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titrePage" value="Mon panier"/>
<c:set var="menuActif" value="panier"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Panier (EJB @Stateful)</p>
    <h1>Mon panier</h1>
  </div>
  <a href="${ctx}/produits" class="bouton bouton-contour">Continuer mes achats</a>
</header>

<%@ include file="/WEB-INF/views/layout/messages.jsp" %>

<c:choose>
  <c:when test="${empty lignes}">
    <div class="vide">
      <p>Votre panier est vide.</p>
      <a href="${ctx}/produits">Ajouter des produits depuis le catalogue</a>
    </div>
  </c:when>
  <c:otherwise>
    <div class="panneau sans-marge">
      <table class="liste">
        <thead>
          <tr>
            <th>Produit</th><th class="nombre">Prix unitaire</th><th class="nombre">Quantité</th>
            <th class="nombre">Sous-total</th><th class="nombre"></th>
          </tr>
        </thead>
        <tbody>
          <c:forEach items="${lignes}" var="l">
            <tr>
              <td>
                <span class="nom-produit"><c:out value="${l.produit.nom}"/></span>
                <c:if test="${l.stockInsuffisant}">
                  <span class="etiquette etiquette-rouge">Stock actuel : ${l.produit.stock}</span>
                </c:if>
              </td>
              <td class="nombre"><fmt:formatNumber value="${l.produit.prix}" minFractionDigits="2" maxFractionDigits="2"/> MAD</td>
              <td class="nombre">${l.quantite}</td>
              <td class="nombre"><b><fmt:formatNumber value="${l.sousTotal}" minFractionDigits="2" maxFractionDigits="2"/> MAD</b></td>
              <td class="nombre">
                <form method="post" action="${ctx}/panier">
                  <input type="hidden" name="action" value="retirer">
                  <input type="hidden" name="produitId" value="${l.produit.id}">
                  <button type="submit" class="bouton-mini danger">Retirer</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
        <tfoot>
          <tr>
            <td colspan="3" class="nombre"><b>Total</b></td>
            <td class="nombre"><b><fmt:formatNumber value="${total}" minFractionDigits="2" maxFractionDigits="2"/> MAD</b></td>
            <td></td>
          </tr>
        </tfoot>
      </table>
    </div>

    <form method="post" action="${ctx}/panier" class="pied-formulaire">
      <input type="hidden" name="action" value="commander">
      <button type="submit" class="bouton">Commander</button>
    </form>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
