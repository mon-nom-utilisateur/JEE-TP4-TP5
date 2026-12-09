package ma.eniad.app.dao;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.sql.DataSource;

/** Bonus : écrit dans la table audit (voir sql/tp5-audit.sql). */
@ApplicationScoped
public class AuditDao {

    private static final String SQL_INSERT = "INSERT INTO audit (message) VALUES (?)";

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    public void ajouter(String message) {
        String texte = message.length() > 255 ? message.substring(0, 255) : message;
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, texte);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Impossible d'écrire dans le journal d'audit", e);
        }
    }
}
