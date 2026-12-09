package ma.eniad.app.dao;

import java.util.List;
import java.util.Optional;
import ma.eniad.app.model.Produit;

/**
 * Contrat d'accès aux produits. Les services ne connaissent que cette interface ;
 * CDI injecte la seule implémentation disponible (ProduitDaoJdbc).
 * TP 5 : aucune méthode ne gère de transaction, c'est le rôle des EJB.
 */
public interface ProduitDao {

    /** Valeurs acceptées pour le paramètre tri (toute autre valeur = "nom"). */
    String TRI_NOM = "nom";
    String TRI_PRIX = "prix";
    String TRI_PRIX_DESC = "prix_desc";
    String TRI_STOCK = "stock";

    List<Produit> trouverTous();

    /** motCle et tri peuvent être null. */
    List<Produit> rechercher(String motCle, String tri);

    Optional<Produit> trouverParId(long id);

    /** @return le produit avec son id généré */
    Produit creer(Produit produit);

    void modifier(Produit produit);

    void supprimer(long id);

    /** TP 5 : @return false si le stock est insuffisant (rien n'est modifié dans ce cas). */
    boolean diminuerStock(long id, int quantite);
}
