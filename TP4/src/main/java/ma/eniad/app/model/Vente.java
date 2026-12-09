package ma.eniad.app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/** Une ligne de l'historique des ventes (bonus : GET /ventes). */
public class Vente {

    private long id;
    private long produitId;
    private String nomProduit;
    private int quantite;
    private BigDecimal prixUnitaire;
    private LocalDateTime dateVente;

    public Vente() {
    }

    public Vente(long id, long produitId, String nomProduit, int quantite,
                 BigDecimal prixUnitaire, LocalDateTime dateVente) {
        this.id = id;
        this.produitId = produitId;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.dateVente = dateVente;
    }

    /** ${v.total} dans la JSP */
    public BigDecimal getTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }

    /** fmt:formatDate ne connaît que java.util.Date */
    public Date getDate() {
        return dateVente == null ? null : java.sql.Timestamp.valueOf(dateVente);
    }

    public long getId() {
        return id;
    }

    public long getProduitId() {
        return produitId;
    }

    public String getNomProduit() {
        return nomProduit;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public LocalDateTime getDateVente() {
        return dateVente;
    }
}
