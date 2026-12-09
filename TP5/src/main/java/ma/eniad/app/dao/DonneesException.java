package ma.eniad.app.dao;

/**
 * Exception non vérifiée levée par la couche DAO.
 * Elle enveloppe la SQLException : le contrôleur ne dépend pas de JDBC.
 * Si personne ne l'attrape, web.xml affiche la page erreur-bd.jsp.
 */
public class DonneesException extends RuntimeException {

    public DonneesException(String message) {
        super(message);
    }

    public DonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
