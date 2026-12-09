<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Déclarée dans web.xml pour toute DonneesException non traitée.
     On n'affiche PAS le détail technique (requête, nom de table...) : il reste dans les logs de Tomcat. --%>
<% response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE); %>
<c:set var="titrePage" value="Base de données indisponible"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Erreur</p>
    <h1>La base de données ne répond pas</h1>
  </div>
</header>

<div class="panneau page-erreur">
  <p class="message message-erreur"><c:out value="${requestScope['jakarta.servlet.error.exception'].message}"/>.</p>
  <p>L'opération n'a pas pu être réalisée. Aucune donnée n'a été perdue.</p>
  <ul>
    <li>Vérifiez que le serveur MySQL est démarré.</li>
    <li>Vérifiez les paramètres de <code>db.properties</code> (URL, utilisateur, mot de passe).</li>
    <li>Réessayez dans quelques instants.</li>
  </ul>
  <p style="margin-top:20px"><a href="${ctx}/dashboard" class="bouton">Réessayer</a></p>
</div>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
