package ma.eniad.app.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import ma.eniad.app.model.LignePanier;
import ma.eniad.app.model.Produit;

/**
 * Panier d'UN utilisateur.
 * @Stateful : une instance par client, qui garde son état (les lignes) entre deux appels.
 * Sérialisable : le conteneur peut la "passiver" sur disque si la mémoire manque.
 * Bonus : un panier inactif pendant 20 minutes est détruit par le conteneur.
 */
@Stateful
@StatefulTimeout(value = 20, unit = TimeUnit.MINUTES)
public class PanierService implements Serializable {

    private static final long serialVersionUID = 1L;

    /** produitId -> quantité, dans l'ordre d'ajout. On relit le produit à l'affichage (prix à jour). */
    private final Map<Long, Integer> quantites = new LinkedHashMap<>();

    @EJB
    private CatalogueService catalogue;

    @EJB
    private VenteService venteService;

    @EJB
    private AuditService audit;

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être positive.");
        }
        Produit produit = catalogue.trouver(produitId)
                .orElseThrow(() -> new RegleMetierException("Ce produit n'existe pas."));
        quantites.merge(produit.getId(), quantite, Integer::sum);
    }

    public void retirer(long produitId) {
        quantites.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        List<LignePanier> lignes = new ArrayList<>();
        // copie pour pouvoir retirer un produit supprimé du catalogue entre-temps
        for (Map.Entry<Long, Integer> e : new ArrayList<>(quantites.entrySet())) {
            catalogue.trouver(e.getKey()).ifPresentOrElse(
                    p -> lignes.add(new LignePanier(p, e.getValue())),
                    () -> quantites.remove(e.getKey()));
        }
        return lignes;
    }

    public BigDecimal getTotal() {
        return getLignes().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isVide() {
        return quantites.isEmpty();
    }

    /**
     * Vend toutes les lignes en UNE SEULE transaction (REQUIRED) : chaque appel à
     * venteService.vendre() rejoint cette transaction. Si une ligne échoue, tout est annulé.
     *
     * @Remove : après une commande réussie, le conteneur détruit ce panier.
     * retainIfException = true : si la commande est refusée, le panier est CONSERVÉ.
     */
    @Remove(retainIfException = true)
    public void commander() {
        if (quantites.isEmpty()) {
            throw new RegleMetierException("Votre panier est vide.");
        }
        String resume = resume();
        try {
            for (Map.Entry<Long, Integer> ligne : quantites.entrySet()) {
                venteService.vendre(ligne.getKey(), ligne.getValue());
            }
        } catch (RuntimeException e) {
            // Bonus : REQUIRES_NEW, la trace survit au rollback de la commande
            audit.journaliser("Commande REFUSÉE [" + resume + "] : " + e.getMessage());
            throw e;
        }
        audit.journaliser("Commande validée [" + resume + "] total " + getTotal() + " MAD");
    }

    private String resume() {
        StringBuilder sb = new StringBuilder();
        for (LignePanier l : getLignes()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(l.getQuantite()).append(" x ").append(l.getProduit().getNom());
        }
        return sb.toString();
    }
}
