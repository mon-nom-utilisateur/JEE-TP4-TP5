package ma.eniad.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import ma.eniad.app.model.Vente;

/**
 * TP 5 : bean CDI. Plus de setAutoCommit / commit / rollback :
 * la connexion vient d'une DataSource JTA, la transaction appartient à l'EJB appelant.
 */
@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {

    /** Le prix unitaire est recopié depuis produit, dans la même requête. */
    private static final String SQL_INSERT =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) "
            + "SELECT id, ?, prix FROM produit WHERE id = ?";
    private static final String SQL_COMPTER =
            "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
    private static final String SQL_HISTORIQUE =
            "SELECT v.id, v.produit_id, p.nom, v.quantite, v.prix_unitaire, v.date_vente "
            + "FROM vente v JOIN produit p ON p.id = v.produit_id "
            + "ORDER BY v.date_vente DESC, v.id DESC";

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public void enregistrer(long produitId, int quantite) {
        // Question 3 du TP 4 / Question 2 du TP 5 : remplacer "vente" par "ventes" ici pour provoquer une erreur
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, quantite);
            ps.setLong(2, produitId);
            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Produit " + produitId + " introuvable : vente non enregistrée");
            }
        } catch (SQLException e) {
            throw new DonneesException("La vente n'a pas pu être enregistrée", e);
        }
    }

    @Override
    public long compterPourProduit(long produitId) {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_COMPTER)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de compter les ventes du produit " + produitId, e);
        }
    }

    @Override
    public List<Vente> historique() {
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_HISTORIQUE);
             ResultSet rs = ps.executeQuery()) {
            List<Vente> ventes = new ArrayList<>();
            while (rs.next()) {
                ventes.add(new Vente(
                        rs.getLong("id"),
                        rs.getLong("produit_id"),
                        rs.getString("nom"),
                        rs.getInt("quantite"),
                        rs.getBigDecimal("prix_unitaire"),
                        rs.getTimestamp("date_vente").toLocalDateTime()));
            }
            return ventes;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lire l'historique des ventes", e);
        }
    }
}
