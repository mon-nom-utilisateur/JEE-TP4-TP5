package ma.eniad.app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Fournit les connexions JDBC. C'est la SEULE classe qui sait où est la base.
 *
 * - Par défaut : DriverManager + src/main/resources/db.properties.
 * - Bonus pool : si une DataSource "jdbc/boutique" est déclarée dans META-INF/context.xml,
 *   elle est utilisée à la place (Tomcat garde alors les connexions ouvertes et les réutilise).
 *
 * Chaque appel à getConnection() doit être fermé par l'appelant (try-with-resources).
 */
public final class FabriqueConnexion {

    private static final String FICHIER = "db.properties";
    private static final String NOM_JNDI = "java:comp/env/jdbc/boutique";

    private static final Properties CONFIG = new Properties();
    private static final DataSource POOL = chercherPool();

    static {
        if (POOL == null) {
            try (InputStream in = FabriqueConnexion.class.getClassLoader().getResourceAsStream(FICHIER)) {
                if (in == null) {
                    throw new IllegalStateException(FICHIER + " introuvable dans le classpath (src/main/resources)");
                }
                CONFIG.load(in);
                // Inutile depuis JDBC 4 en Java SE, mais nécessaire sous Tomcat quand le pilote est dans WEB-INF/lib
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (IOException | ClassNotFoundException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    private FabriqueConnexion() {
    }

    public static Connection getConnection() throws SQLException {
        if (POOL != null) {
            return POOL.getConnection();     // connexion empruntée au pool : close() la rend au pool
        }
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.utilisateur"),
                CONFIG.getProperty("db.motDePasse"));
    }

    /** @return la DataSource Tomcat si elle est déclarée, sinon null. */
    private static DataSource chercherPool() {
        try {
            return (DataSource) new InitialContext().lookup(NOM_JNDI);
        } catch (NamingException | RuntimeException e) {
            return null;                     // pas de context.xml : on reste sur DriverManager
        }
    }
}
