package ma.eniad.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import ma.eniad.app.model.Produit;

/**
 * Implémentation JDBC de ProduitDao (base MySQL "boutique").
 * TP 5 : bean CDI qui reçoit la DataSource du serveur (JTA) au lieu de FabriqueConnexion.
 * Règles : PreparedStatement pour toute valeur, try-with-resources partout,
 * colonnes nommées, chaque SQLException est enveloppée dans une DonneesException.
 */
@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLONNES = "id, nom, description, prix, stock";

    private static final String SQL_PAR_ID =
            "SELECT " + COLONNES + " FROM produit WHERE id = ?";
    private static final String SQL_RECHERCHE =
            "SELECT " + COLONNES + " FROM produit WHERE nom LIKE ? ORDER BY ";
    private static final String SQL_INSERT =
            "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM produit WHERE id = ?";
    /** "AND stock >= ?" : MySQL refuse lui-même de passer sous zéro, même avec deux ventes simultanées. */
    private static final String SQL_DIMINUER_STOCK =
            "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";

    /**
     * Liste blanche pour le tri. Un "?" ne peut remplacer qu'une VALEUR, pas un nom de colonne :
     * le ORDER BY est donc concaténé, mais UNIQUEMENT avec un texte choisi ici, jamais avec la saisie.
     */
    private static final Map<String, String> ORDRES = Map.of(
            TRI_NOM, "nom, id",
            TRI_PRIX, "prix, id",
            TRI_PRIX_DESC, "prix DESC, id",
            TRI_STOCK, "stock, id");

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String ordre = tri == null ? ORDRES.get(TRI_NOM) : ORDRES.getOrDefault(tri, ORDRES.get(TRI_NOM));
        String motif = "%" + echapperLike(motCle == null ? "" : motCle.trim()) + "%";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_RECHERCHE + ordre)) {
            ps.setString(1, motif);
            try (ResultSet rs = ps.executeQuery()) {
                List<Produit> produits = new ArrayList<>();
                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
                return produits;
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lire les produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lire le produit " + id, e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, produit);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    produit.setId(cles.getLong(1));      // id attribué par AUTO_INCREMENT
                }
            }
            return produit;
        } catch (SQLException e) {
            throw traduire("Impossible d'enregistrer le produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
            remplir(ps, produit);
            ps.setLong(5, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduire("Impossible de modifier le produit " + produit.getId(), e);
        }
    }

    @Override
    public void supprimer(long id) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduire("Impossible de supprimer le produit " + id, e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_DIMINUER_STOCK)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;          // 0 ligne modifiée = stock insuffisant
        } catch (SQLException e) {
            throw new DonneesException("Impossible de mettre à jour le stock du produit " + id, e);
        }
    }

    // ----- Méthodes privées -----

    /** Transforme la ligne courante du ResultSet en Produit. */
    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }

    /** Paramètres 1 à 4 communs à INSERT et UPDATE. */
    private static void remplir(PreparedStatement ps, Produit p) throws SQLException {
        ps.setString(1, p.getNom());
        ps.setString(2, p.getDescription() == null || p.getDescription().isBlank() ? null : p.getDescription());
        ps.setBigDecimal(3, p.getPrix());
        ps.setInt(4, p.getStock());
    }

    /** TP 5 : la règle "produit déjà vendu" est vérifiée AVANT par CatalogueService. */
    private static DonneesException traduire(String message, SQLException e) {
        return new DonneesException(message, e);
    }

    /** Dans un LIKE, % et _ sont des jokers : on les échappe pour chercher le caractère lui-même. */
    private static String echapperLike(String texte) {
        return texte.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
