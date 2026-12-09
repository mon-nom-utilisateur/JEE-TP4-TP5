package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.model.Produit;
import ma.eniad.app.model.Vente;

/**
 * Vente d'un produit SANS code transactionnel : comparer avec VenteDaoJdbc.vendre du TP 4.
 *
 * Transaction déclarative : le conteneur démarre une transaction JTA avant vendre()
 * (REQUIRED par défaut), la valide si la méthode se termine normalement, l'annule si elle
 * lève une exception système ou une @ApplicationException(rollback = true).
 * Appelée depuis PanierService.commander(), vendre() REJOINT la transaction de la commande.
 */
@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être positive.");
        }
        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Ce produit n'existe pas."));

        // 1re écriture : refusée par MySQL si le stock ne suffit pas
        if (!produitDao.diminuerStock(produitId, quantite)) {
            throw new StockInsuffisantException(produit.getNom(), produit.getStock(), quantite);
        }

        // 2e écriture : même transaction que la première, sans rien écrire pour cela
        venteDao.enregistrer(produitId, quantite);
    }

    /** Bonus : historique des ventes (lecture seule). */
    public List<Vente> historique() {
        return venteDao.historique();
    }
}
