package ma.eniad.app.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vérifie les champs saisis dans le formulaire et construit le Produit.
 * Classe séparée de la servlet : la servlet reste courte et la validation est réutilisable.
 */
public class ProduitValidator {

    private final Map<String, String> erreurs = new LinkedHashMap<>();
    private final Produit produit = new Produit();

    public ProduitValidator(Long id, String nom, String description, String prix, String stock) {
        produit.setId(id);
        verifierNom(texte(nom));
        verifierDescription(texte(description));
        verifierPrix(texte(prix));
        verifierStock(texte(stock));
    }

    private void verifierNom(String nom) {
        produit.setNom(nom);
        if (nom.isEmpty()) {
            erreurs.put("nom", "Veuillez saisir un nom.");
        } else if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Entre 2 et 50 caractères.");
        }
    }

    private void verifierDescription(String description) {
        produit.setDescription(description);
        if (description.length() > 255) {
            erreurs.put("description", "255 caractères maximum.");
        }
    }

    private void verifierPrix(String prix) {
        if (prix.isEmpty()) {
            erreurs.put("prix", "Veuillez saisir un prix.");
            return;
        }
        try {
            BigDecimal valeur = new BigDecimal(prix.replace(",", "."));
            produit.setPrix(valeur);
            if (valeur.compareTo(BigDecimal.ZERO) <= 0) {
                erreurs.put("prix", "Le prix doit être supérieur à 0.");
            }
        } catch (NumberFormatException e) {
            erreurs.put("prix", "Prix invalide (exemple : 120.50).");
        }
    }

    private void verifierStock(String stock) {
        if (stock.isEmpty()) {
            produit.setStock(0);        // vide = 0
            return;
        }
        try {
            int valeur = Integer.parseInt(stock);
            produit.setStock(valeur);
            if (valeur < 0) {
                erreurs.put("stock", "Le stock ne peut pas être négatif.");
            }
        } catch (NumberFormatException e) {
            erreurs.put("stock", "Le stock doit être un entier.");
        }
    }

    private static String texte(String s) {
        return s == null ? "" : s.trim();
    }

    public boolean estValide() {
        return erreurs.isEmpty();
    }

    public Map<String, String> getErreurs() {
        return erreurs;
    }

    public Produit getProduit() {
        return produit;
    }
}
