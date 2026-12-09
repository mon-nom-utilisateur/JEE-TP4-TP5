<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titrePage" value="Catalogue"/>
<c:set var="menuActif" value="produits"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Produits</p>
    <h1>Catalogue</h1>
  </div>
  <div class="actions">
    <a href="${ctx}/panier" class="bouton bouton-contour">Mon panier</a>
    <a href="${ctx}/produits?action=new" class="bouton">Nouveau produit</a>
  </div>
</header>

<%@ include file="/WEB-INF/views/layout/messages.jsp" %>

<form method="get" action="${ctx}/produits" class="barre-outils">
  <input type="search" name="q" value="${fn:escapeXml(param.q)}" placeholder="Rechercher un produit">
  <%-- TP 4 : tri. Valeurs contrôlées par une liste blanche dans le DAO --%>
  <select name="tri" aria-label="Trier">
    <option value="nom">Trier : nom (A → Z)</option>
    <option value="prix" ${param.tri == 'prix' ? 'selected' : ''}>Trier : prix croissant</option>
    <option value="prix_desc" ${param.tri == 'prix_desc' ? 'selected' : ''}>Trier : prix décroissant</option>
    <option value="stock" ${param.tri == 'stock' ? 'selected' : ''}>Trier : stock</option>
  </select>
  <button type="submit" class="bouton bouton-contour">Appliquer</button>
</form>

<c:choose>
  <c:when test="${empty produits}">
    <div class="vide">
      <p>Aucun produit.</p>
      <a href="${ctx}/produits?action=new">Ajouter le premier produit</a>
    </div>
  </c:when>
  <c:otherwise>
    <div class="panneau sans-marge">
      <table class="liste">
        <thead>
          <tr>
            <th>#</th><th>Produit</th><th class="nombre">Prix</th>
            <th>Stock</th><th>Vendre / Panier</th><th class="nombre">Actions</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach items="${produits}" var="p">
            <tr>
              <td class="discret">${p.id}</td>
              <td>
                <span class="nom-produit"><c:out value="${p.nom}"/></span>
                <span class="description"><c:out value="${p.description}"/></span>
              </td>
              <td class="nombre">
                <fmt:formatNumber value="${p.prix}" minFractionDigits="2" maxFractionDigits="2"/> MAD
              </td>
              <td>
                <c:choose>
                  <c:when test="${p.stock == 0}"><span class="etiquette etiquette-rouge">0 · Rupture</span></c:when>
                  <c:otherwise><span class="etiquette">${p.stock} en stock</span></c:otherwise>
                </c:choose>
              </td>
              <td>
                <%-- TP 4 : vente directe (POST /ventes) ; TP 5 : même quantité envoyée au panier (POST /panier) --%>
                <form method="post" action="${ctx}/ventes" class="form-vente">
                  <input type="hidden" name="produitId" value="${p.id}">
                  <input type="number" name="quantite" value="1" min="1" max="1000"
                         aria-label="Quantité" ${p.stock == 0 ? 'disabled' : ''}>
                  <button type="submit" class="bouton-mini" ${p.stock == 0 ? 'disabled' : ''}>Vendre</button>
                  <button type="submit" class="bouton-mini" formaction="${ctx}/panier"
                          name="action" value="ajouter" ${p.stock == 0 ? 'disabled' : ''}>Au panier</button>
                </form>
              </td>
              <td class="nombre">
                <div class="actions">
                  <a href="${ctx}/produits?action=edit&amp;id=${p.id}" class="bouton-mini">Modifier</a>
                  <form method="post" action="${ctx}/produits"
                        onsubmit="return confirm('Voulez-vous vraiment supprimer ce produit ?')">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${p.id}">
                    <button type="submit" class="bouton-mini danger">Supprimer</button>
                  </form>
                </div>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<p><a href="${ctx}/dashboard" class="retour">&larr; Retour au tableau de bord</a></p>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
