package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.model.Produit;

/**
 * Service catalogue : règles métier sur les produits.
 * @Stateless : le conteneur gère un pool d'instances, l'injection et les transactions.
 * Chaque méthode publique s'exécute dans une transaction (REQUIRED par défaut).
 */
@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    /** Création si l'id est null, modification sinon. */
    public Produit enregistrer(Produit produit) {
        if (produit.getId() == null) {
            return produitDao.creer(produit);
        }
        if (produitDao.trouverParId(produit.getId()).isEmpty()) {
            throw new RegleMetierException("Ce produit n'existe plus.");
        }
        produitDao.modifier(produit);
        return produit;
    }

    /** Refusé si le produit a déjà été vendu : on vérifie AVANT de supprimer. */
    public void supprimer(long id) {
        Produit produit = produitDao.trouverParId(id)
                .orElseThrow(() -> new RegleMetierException("Ce produit n'existe pas."));

        long ventes = venteDao.compterPourProduit(id);
        if (ventes > 0) {
            throw new RegleMetierException("Impossible de supprimer « " + produit.getNom()
                    + " » : ce produit a déjà été vendu (" + ventes + " vente(s)).");
        }
        produitDao.supprimer(id);
    }
}
