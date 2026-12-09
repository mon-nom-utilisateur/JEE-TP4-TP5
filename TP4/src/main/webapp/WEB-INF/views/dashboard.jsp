<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="Accueil"/>
<c:set var="menuActif" value="dashboard"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Tableau de bord</p>
    <h1>Bonjour, <c:out value="${user}"/></h1>
  </div>
  <a href="${ctx}/produits?action=new" class="bouton">Ajouter un produit</a>
</header>

<div class="grille-stats">
  <div class="stat">
    <p class="stat-libelle">Produits au catalogue</p>
    <p class="stat-valeur">${nbProduits}</p>
  </div>
  <div class="stat">
    <p class="stat-libelle">En rupture de stock</p>
    <p class="stat-valeur ${nbRuptures > 0 ? 'texte-alerte' : ''}">${nbRuptures}</p>
  </div>
  <div class="stat">
    <p class="stat-libelle">Valeur totale du stock</p>
    <p class="stat-valeur"><fmt:formatNumber value="${valeurStock}" minFractionDigits="2" maxFractionDigits="2"/> <small>MAD</small></p>
  </div>
</div>

<div class="panneau">
  <h2>Raccourcis</h2>
  <div class="raccourcis">
    <a href="${ctx}/produits">Voir tout le catalogue &rarr;</a>
    <a href="${ctx}/produits?tri=prix">Produits triés par prix &rarr;</a>
    <a href="${ctx}/ventes">Historique des ventes &rarr;</a>
    <a href="${ctx}/logout">Se déconnecter &rarr;</a>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
