package ma.eniad.app.web;

import jakarta.ejb.NoSuchEJBException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import ma.eniad.app.service.PanierService;
import ma.eniad.app.service.RegleMetierException;

/**
 * GET  /panier : affiche le panier.
 * POST /panier : action = ajouter | retirer | commander, puis redirection (PRG).
 *
 * Question 4 : PAS de "@EJB PanierService panier;" ici. Une servlet n'a qu'UNE instance,
 * partagée par tous les utilisateurs : ils auraient tous le même panier.
 * Chaque utilisateur obtient donc SON panier par JNDI, rangé dans SA session HTTP.
 */
@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final String ATTRIBUT = "panier";
    private static final String NOM_JNDI = "java:module/PanierService";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PanierService panier = panier(req);
        try {
            req.setAttribute("lignes", panier.getLignes());
            req.setAttribute("total", panier.getTotal());
        } catch (NoSuchEJBException e) {
            panierExpire(req, resp);
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        Long produitId = Flash.convertirLong(req.getParameter("produitId"));
        String destination = "/panier";

        try {
            PanierService panier = panier(req);
            if ("ajouter".equals(action)) {
                Integer quantite = Flash.convertirQuantite(req.getParameter("quantite"), VenteServlet.QUANTITE_MAX);
                destination = "/produits";                 // on reste dans le catalogue
                if (produitId == null || quantite == null) {
                    Flash.erreur(req, "Quantité invalide : saisissez un entier entre 1 et "
                            + VenteServlet.QUANTITE_MAX + ".");
                } else {
                    panier.ajouter(produitId, quantite);
                    Flash.succes(req, quantite + " article(s) ajouté(s) au panier.");
                }
            } else if ("retirer".equals(action) && produitId != null) {
                panier.retirer(produitId);
                Flash.succes(req, "Produit retiré du panier.");
            } else if ("commander".equals(action)) {
                panier.commander();
                // @Remove : le bean est détruit par le conteneur, la référence n'est plus utilisable
                req.getSession().removeAttribute(ATTRIBUT);
                Flash.succes(req, "Commande validée. Merci !");
            } else {
                Flash.erreur(req, "Action inconnue.");
            }
        } catch (RegleMetierException e) {
            // Commande refusée : rollback + panier conservé (retainIfException = true)
            Flash.erreur(req, "commander".equals(action)
                    ? "Commande refusée, votre panier est conservé. " + e.getMessage()
                    : e.getMessage());
        } catch (NoSuchEJBException e) {
            panierExpire(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    /** Recherche JNDI une seule fois par utilisateur, puis le panier est gardé dans la session. */
    private PanierService panier(HttpServletRequest req) throws ServletException {
        HttpSession session = req.getSession();
        PanierService panier = (PanierService) session.getAttribute(ATTRIBUT);
        if (panier == null) {
            try {
                panier = (PanierService) new InitialContext().lookup(NOM_JNDI);
            } catch (NamingException e) {
                throw new ServletException("Panier introuvable dans JNDI : " + NOM_JNDI, e);
            }
            session.setAttribute(ATTRIBUT, panier);
        }
        return panier;
    }

    /** Bonus @StatefulTimeout : le conteneur a détruit le panier après 20 minutes d'inactivité. */
    private void panierExpire(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.getSession().removeAttribute(ATTRIBUT);
        Flash.erreur(req, "Votre panier a expiré après 20 minutes d'inactivité. Il a été vidé.");
        resp.sendRedirect(req.getContextPath() + "/panier");
    }
}
