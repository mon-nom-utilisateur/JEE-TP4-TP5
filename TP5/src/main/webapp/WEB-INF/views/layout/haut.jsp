<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>${titrePage} | Stock Manager</title>
  <link rel="stylesheet" href="${ctx}/assets/app.css">
</head>
<body class="${cookie.theme.value == 'dark' ? 'theme-sombre' : ''}">
<div class="app">
  <aside class="menu">
    <div class="logo">
      <span class="logo-icone">S</span>
      <span>Stock Manager</span>
    </div>
    <nav>
      <a href="${ctx}/dashboard" class="${menuActif == 'dashboard' ? 'actif' : ''}">Accueil</a>
      <a href="${ctx}/produits" class="${menuActif == 'produits' ? 'actif' : ''}">Catalogue</a>
      <a href="${ctx}/produits?action=new" class="${menuActif == 'ajout' ? 'actif' : ''}">Nouveau produit</a>
      <a href="${ctx}/panier" class="${menuActif == 'panier' ? 'actif' : ''}">Mon panier</a>
      <a href="${ctx}/ventes" class="${menuActif == 'ventes' ? 'actif' : ''}">Ventes</a>
    </nav>
    <div class="menu-bas">
      <p class="connecte">Connecté : <b><c:out value="${sessionScope.user}"/></b></p>
      <form method="post" action="${ctx}/theme">
        <button type="submit" class="lien-menu">
          ${cookie.theme.value == 'dark' ? 'Mode clair' : 'Mode sombre'}
        </button>
      </form>
      <a href="${ctx}/logout" class="lien-menu deconnexion">Déconnexion</a>
    </div>
  </aside>
  <section class="contenu">
