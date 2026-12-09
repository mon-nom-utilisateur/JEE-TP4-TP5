<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Connexion | Stock Manager</title>
  <link rel="stylesheet" href="${ctx}/assets/app.css">
</head>
<body class="${cookie.theme.value == 'dark' ? 'theme-sombre' : ''}">
<div class="page-login">
  <div class="login-gauche">
    <span class="logo-icone grand">S</span>
    <h1>Stock Manager</h1>
    <p>Gérez votre catalogue de produits simplement : ajout, modification, suivi du stock.</p>
  </div>

  <div class="login-droite">
    <form method="post" action="${ctx}/login" class="boite-login">
      <h2>Se connecter</h2>

      <c:if test="${not empty erreur}">
        <p class="message message-erreur"><c:out value="${erreur}"/></p>
      </c:if>

      <div class="champ">
        <label for="username">Identifiant</label>
        <input id="username" name="username" type="text" value="${fn:escapeXml(loginSaisi)}" required autofocus>
      </div>
      <div class="champ">
        <label for="password">Mot de passe</label>
        <input id="password" name="password" type="password" required>
      </div>

      <button type="submit" class="bouton bouton-plein">Connexion</button>
      <p class="aide">Démo : admin / password</p>
    </form>
  </div>
</div>
</body>
</html>
