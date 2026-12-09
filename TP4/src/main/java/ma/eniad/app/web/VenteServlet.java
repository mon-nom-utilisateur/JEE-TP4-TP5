package ma.eniad.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Optional;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.listener.AppInitListener;
import ma.eniad.app.model.Produit;

/**
 * POST /ventes : vend un produit (formulaire "Vendre" de list.jsp) puis revient au catalogue.
 * GET  /ventes : historique des ventes (bonus).
 */
@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private static final int QUANTITE_MAX = 1000;

    private ProduitDao produitDao;
    private VenteDao venteDao;

    @Override
    public void init() {
        produitDao = (ProduitDao) getServletContext().getAttribute(AppInitListener.PRODUIT_DAO);
        venteDao = (VenteDao) getServletContext().getAttribute(AppInitListener.VENTE_DAO);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("ventes", venteDao.historique());
        req.getRequestDispatcher("/WEB-INF/views/ventes/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        traiterVente(req);
        resp.sendRedirect(req.getContextPath() + "/produits");     // PRG
    }

    private void traiterVente(HttpServletRequest req) {
        Long produitId = Flash.convertirLong(req.getParameter("produitId"));
        Integer quantite = convertirQuantite(req.getParameter("quantite"));

        if (quantite == null) {
            Flash.erreur(req, "Quantité invalide : saisissez un entier entre 1 et " + QUANTITE_MAX + ".");
            return;
        }
        Optional<Produit> produit = produitId == null ? Optional.empty() : produitDao.trouverParId(produitId);
        if (produit.isEmpty()) {
            Flash.erreur(req, "Ce produit n'existe pas.");
            return;
        }

        String nom = produit.get().getNom();
        try {
            venteDao.vendre(produitId, quantite);
            Flash.succes(req, "Vente enregistrée : " + quantite + " × « " + nom + " ».");
        } catch (StockInsuffisantException e) {
            Flash.erreur(req, "Stock insuffisant pour « " + nom + " » : " + quantite
                    + " demandé(s), " + e.getStockDisponible() + " disponible(s). Rien n'a été modifié.");
        } catch (IllegalArgumentException e) {
            Flash.erreur(req, e.getMessage());
        }
    }

    private static Integer convertirQuantite(String valeur) {
        Long q = Flash.convertirLong(valeur);
        return q == null || q < 1 || q > QUANTITE_MAX ? null : q.intValue();
    }
}
