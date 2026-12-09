package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import ma.eniad.app.model.Produit;

/**
 * Ancien ProduitDAO du TP 3 : produits stockés en mémoire (perdus au redémarrage).
 * Gardé pour montrer qu'on peut changer d'implémentation sans toucher au contrôleur.
 */
public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> stockage = new ConcurrentHashMap<>();
    private final AtomicLong compteur = new AtomicLong();

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
        creer(new Produit(null, "Clavier", "Clavier mécanique", new BigDecimal("249.00"), 12));
        creer(new Produit(null, "Écran", "Écran 24 pouces", new BigDecimal("1490.00"), 0));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String filtre = motCle == null ? "" : motCle.trim().toLowerCase();
        return stockage.values().stream()
                .filter(p -> p.getNom().toLowerCase().contains(filtre))
                .sorted(ordre(tri))
                .collect(Collectors.toList());
    }

    private static Comparator<Produit> ordre(String tri) {
        // Collator : "Écran" est rangé avec les E, comme le fait MySQL
        Comparator<Produit> parNom = Comparator.comparing(Produit::getNom, Collator.getInstance(Locale.FRENCH));
        Comparator<Produit> resultat;
        if (TRI_PRIX.equals(tri)) {
            resultat = Comparator.comparing(Produit::getPrix);
        } else if (TRI_PRIX_DESC.equals(tri)) {
            resultat = Comparator.comparing(Produit::getPrix).reversed();
        } else if (TRI_STOCK.equals(tri)) {
            resultat = Comparator.comparingInt(Produit::getStock);
        } else {
            resultat = parNom;                                   // "nom" ou valeur inconnue
        }
        return resultat.thenComparing(Produit::getId);
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(stockage.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(compteur.incrementAndGet());
        stockage.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        stockage.replace(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        stockage.remove(id);
    }
}
