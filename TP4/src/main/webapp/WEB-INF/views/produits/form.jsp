<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="modification" value="${not empty produit.id}"/>
<c:set var="titrePage" value="${modification ? 'Modifier le produit' : 'Nouveau produit'}"/>
<c:set var="menuActif" value="${modification ? 'produits' : 'ajout'}"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Produits</p>
    <h1>${titrePage}</h1>
  </div>
</header>

<form method="post" action="${ctx}/produits" class="panneau formulaire" novalidate>
  <c:if test="${modification}">
    <input type="hidden" name="id" value="${produit.id}">
  </c:if>

  <div class="champ ${not empty erreurs.nom ? 'en-erreur' : ''}">
    <label for="nom">Nom du produit</label>
    <input id="nom" name="nom" type="text" value="${fn:escapeXml(produit.nom)}">
    <c:if test="${not empty erreurs.nom}"><span class="texte-erreur">${erreurs.nom}</span></c:if>
  </div>

  <div class="champ ${not empty erreurs.description ? 'en-erreur' : ''}">
    <label for="description">Description <em>(facultatif)</em></label>
    <textarea id="description" name="description" rows="4"><c:out value="${produit.description}"/></textarea>
    <c:if test="${not empty erreurs.description}"><span class="texte-erreur">${erreurs.description}</span></c:if>
  </div>

  <div class="ligne">
    <div class="champ ${not empty erreurs.prix ? 'en-erreur' : ''}">
      <label for="prix">Prix (MAD)</label>
      <input id="prix" name="prix" type="text"
             value="${fn:escapeXml(not empty param.prix ? param.prix : produit.prix)}">
      <c:if test="${not empty erreurs.prix}"><span class="texte-erreur">${erreurs.prix}</span></c:if>
    </div>
    <div class="champ ${not empty erreurs.stock ? 'en-erreur' : ''}">
      <label for="stock">Quantité en stock</label>
      <input id="stock" name="stock" type="text"
             value="${fn:escapeXml(param.stock != null ? param.stock : produit.stock)}">
      <c:if test="${not empty erreurs.stock}"><span class="texte-erreur">${erreurs.stock}</span></c:if>
    </div>
  </div>

  <div class="pied-formulaire">
    <a href="${ctx}/produits" class="bouton bouton-contour">Annuler</a>
    <button type="submit" class="bouton">${modification ? 'Mettre à jour' : 'Créer le produit'}</button>
  </div>
</form>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
