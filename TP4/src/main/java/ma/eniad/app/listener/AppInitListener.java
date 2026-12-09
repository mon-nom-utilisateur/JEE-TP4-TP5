package ma.eniad.app.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.ProduitDaoJdbc;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.dao.VenteDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {

    public static final String PRODUIT_DAO = "produitDao";
    public static final String VENTE_DAO = "venteDao";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext application = event.getServletContext();

        // TP 4 : la SEULE ligne qui change pour passer de la mémoire à MySQL
        // ProduitDao produitDao = new ProduitDaoMemoire();
        ProduitDao produitDao = new ProduitDaoJdbc();

        VenteDao venteDao = new VenteDaoJdbc();

        application.setAttribute(PRODUIT_DAO, produitDao);
        application.setAttribute(VENTE_DAO, venteDao);
        application.log("TP4 : " + produitDao.getClass().getSimpleName() + " et "
                + venteDao.getClass().getSimpleName() + " partagés dans le ServletContext");
    }
}
