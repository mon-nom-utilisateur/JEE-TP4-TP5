package ma.eniad.app.dao;

import java.util.List;
import ma.eniad.app.model.Vente;

/** TP 5 : la vente est découpée en opérations simples, sans commit ni rollback. */
public interface VenteDao {

    /** Insère une ligne dans vente, avec le prix actuel du produit comme prix unitaire. */
    void enregistrer(long produitId, int quantite);

    /** Nombre de ventes du produit (utilisé pour refuser sa suppression). */
    long compterPourProduit(long produitId);

    /** Toutes les ventes, de la plus récente à la plus ancienne (bonus du TP 4). */
    List<Vente> historique();
}
