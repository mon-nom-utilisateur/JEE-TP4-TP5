package ma.eniad.app.model;

import java.io.Serializable;
import java.math.BigDecimal;

/** Une ligne du panier : produit, quantité et sous-total (prix actuel × quantité). */
public class LignePanier implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Produit produit;
    private final int quantite;

    public LignePanier(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    /** ${ligne.sousTotal} dans la JSP */
    public BigDecimal getSousTotal() {
        return produit.getPrix().multiply(BigDecimal.valueOf(quantite));
    }

    /** Pour prévenir l'utilisateur avant la commande (la vérification réelle a lieu à la commande). */
    public boolean isStockInsuffisant() {
        return quantite > produit.getStock();
    }
}
