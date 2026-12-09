<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Déclarée dans web.xml pour DonneesException et EJBException (exception système d'un EJB).
     Le détail technique reste dans les logs de TomEE ; on n'affiche que le type de l'exception. --%>
<%
    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    request.setAttribute("typeErreur", exception == null ? "inconnue" : exception.getClass().getName());
%>
<c:set var="titrePage" value="Erreur technique"/>
<%@ include file="/WEB-INF/views/layout/haut.jsp" %>

<header class="entete-page">
  <div>
    <p class="surtitre">Erreur</p>
    <h1>Une erreur technique est survenue</h1>
  </div>
</header>

<div class="panneau page-erreur">
  <p class="message message-erreur">L'opération n'a pas pu être réalisée et a été annulée.</p>
  <ul>
    <li>Vérifiez que le serveur MySQL est démarré.</li>
    <li>Vérifiez la DataSource <code>jdbc/boutique</code> dans <code>WEB-INF/resources.xml</code>
        et la présence du pilote MySQL dans le dossier <code>lib</code> de TomEE.</li>
    <li>Consultez la console de TomEE pour le détail.</li>
  </ul>
  <p class="discret" style="margin-top:16px">Type d'exception reçu par la servlet : <code>${typeErreur}</code></p>
  <p style="margin-top:20px"><a href="${ctx}/dashboard" class="bouton">Retour à l'accueil</a></p>
</div>

<%@ include file="/WEB-INF/views/layout/bas.jsp" %>
