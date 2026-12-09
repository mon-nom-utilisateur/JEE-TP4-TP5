package ma.eniad.app.dao;

import java.util.List;
import ma.eniad.app.model.Vente;

public interface VenteDao {

    /**
     * Diminue le stock ET enregistre la vente, dans une seule transaction.
     *
     * @throws StockInsuffisantException si le stock ne suffit pas (rien n'est modifié)
     * @throws IllegalArgumentException  si le produit n'existe pas
     */
    void vendre(long produitId, int quantite) throws StockInsuffisantException;

    /** Bonus : toutes les ventes, de la plus récente à la plus ancienne. */
    List<Vente> historique();
}
