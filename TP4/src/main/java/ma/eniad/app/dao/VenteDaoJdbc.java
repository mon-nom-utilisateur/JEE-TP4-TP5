package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ma.eniad.app.model.Vente;

/**
 * Vente = deux écritures qui doivent réussir ou échouer ENSEMBLE :
 *   1. diminuer le stock du produit ;
 *   2. insérer une ligne dans vente avec le prix du moment.
 * Les deux passent par la MÊME connexion, en mode transaction (autoCommit = false).
 */
public class VenteDaoJdbc implements VenteDao {

    /** FOR UPDATE verrouille la ligne jusqu'au commit : deux ventes simultanées ne peuvent pas lire le même stock. */
    private static final String SQL_LIRE_PRODUIT =
            "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE";
    private static final String SQL_DIMINUER_STOCK =
            "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
    private static final String SQL_INSERT_VENTE =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";
    private static final String SQL_HISTORIQUE =
            "SELECT v.id, v.produit_id, p.nom, v.quantite, v.prix_unitaire, v.date_vente "
            + "FROM vente v JOIN produit p ON p.id = v.produit_id "
            + "ORDER BY v.date_vente DESC, v.id DESC";

    @Override
    public void vendre(long produitId, int quantite) throws StockInsuffisantException {
        try (Connection cn = FabriqueConnexion.getConnection()) {
            cn.setAutoCommit(false);                       // début de la transaction
            try {
                BigDecimal prixUnitaire;
                try (PreparedStatement ps = cn.prepareStatement(SQL_LIRE_PRODUIT)) {
                    ps.setLong(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Ce produit n'existe pas.");
                        }
                        prixUnitaire = rs.getBigDecimal("prix");
                        int stock = rs.getInt("stock");
                        if (stock < quantite) {
                            throw new StockInsuffisantException(stock, quantite);
                        }
                    }
                }

                // 1re écriture : le "AND stock >= ?" protège même sans le verrou
                try (PreparedStatement ps = cn.prepareStatement(SQL_DIMINUER_STOCK)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);
                    if (ps.executeUpdate() == 0) {
                        throw new StockInsuffisantException(0, quantite);
                    }
                }

                // 2e écriture (Question 3 : remplacer "vente" par "ventes" dans SQL_INSERT_VENTE)
                try (PreparedStatement ps = cn.prepareStatement(SQL_INSERT_VENTE)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prixUnitaire);
                    ps.executeUpdate();
                }

                cn.commit();                               // les deux écritures deviennent définitives
            } catch (SQLException | StockInsuffisantException | RuntimeException e) {
                cn.rollback();                             // on annule tout ce qui a été fait
                throw e;
            } finally {
                cn.setAutoCommit(true);                    // important si la connexion retourne dans un pool
            }
        } catch (SQLException e) {
            throw new DonneesException("La vente n'a pas pu être enregistrée", e);
        }
    }

    @Override
    public List<Vente> historique() {
        try (Connection cn = FabriqueConnexion.getConnection();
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
