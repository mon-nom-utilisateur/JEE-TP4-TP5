package ma.eniad.app.dao;

/**
 * Violation d'une contrainte de la base (clé étrangère, unicité, CHECK...).
 * Exemple : supprimer un produit qui apparaît déjà dans la table vente.
 */
public class ContrainteException extends DonneesException {

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}
