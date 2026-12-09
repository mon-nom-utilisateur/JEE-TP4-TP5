package ma.eniad.app.service;

import jakarta.ejb.ApplicationException;

/**
 * Refus métier (produit déjà vendu, quantité invalide, panier vide...).
 *
 * @ApplicationException : le conteneur EJB transmet l'exception TELLE QUELLE au client
 * (pas d'enveloppe EJBException) ; rollback = true : la transaction en cours est annulée.
 * L'annotation est héritée (inherited = true par défaut) : StockInsuffisantException en profite.
 *
 * Question 3 : retirer temporairement cette annotation pour voir la différence.
 */
@ApplicationException(rollback = true)
public class RegleMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegleMetierException(String message) {
        super(message);
    }
}
