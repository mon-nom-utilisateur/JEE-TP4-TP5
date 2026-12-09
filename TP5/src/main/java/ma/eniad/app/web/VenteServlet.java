package ma.eniad.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import ma.eniad.app.service.CatalogueService;
import ma.eniad.app.service.RegleMetierException;
import ma.eniad.app.service.VenteService;

/**
 * POST /ventes : vente directe d'un produit (bouton « Vendre » de list.jsp).
 * GET  /ventes : historique des ventes.
 * TP 5 : passe par VenteService, la transaction est gérée par le conteneur.
 */
@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    static final int QUANTITE_MAX = 1000;

    @EJB
    private VenteService venteService;

    @EJB
    private CatalogueService catalogue;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("ventes", venteService.historique());
        req.getRequestDispatcher("/WEB-INF/views/ventes/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        Long produitId = Flash.convertirLong(req.getParameter("produitId"));
        Integer quantite = Flash.convertirQuantite(req.getParameter("quantite"), QUANTITE_MAX);

        if (produitId == null || quantite == null) {
            Flash.erreur(req, "Quantité invalide : saisissez un entier entre 1 et " + QUANTITE_MAX + ".");
        } else {
            try {
                venteService.vendre(produitId, quantite);
                String nom = catalogue.trouver(produitId).map(p -> p.getNom()).orElse("?");
                Flash.succes(req, "Vente enregistrée : " + quantite + " × « " + nom + " ».");
            } catch (RegleMetierException e) {
                // StockInsuffisantException est une RegleMetierException
                Flash.erreur(req, e.getMessage());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/produits");     // PRG
    }
}
