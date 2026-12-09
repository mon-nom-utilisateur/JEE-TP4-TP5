package ma.eniad.app.model;

import java.io.Serializable;
import java.math.BigDecimal;

/** Entité Produit : un simple JavaBean (constructeur vide + getters/setters). */
public class Produit implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String nom;
    private String description;
    private BigDecimal prix;
    private int stock;

    public Produit() {
    }

    public Produit(Long id, String nom, String description, BigDecimal prix, int stock) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.stock = stock;
    }

    /** Utilisé par la vue : ${p.enRupture} */
    public boolean isEnRupture() {
        return stock == 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
