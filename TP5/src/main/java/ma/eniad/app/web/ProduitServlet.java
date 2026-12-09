package ma.eniad.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Optional;
import ma.eniad.app.model.Produit;
import ma.eniad.app.model.ProduitValidator;
import ma.eniad.app.service.CatalogueService;
import ma.eniad.app.service.RegleMetierException;

/**
 * TP 5 : la servlet ne parle plus qu'à CatalogueService, injecté par le conteneur.
 * Elle garde le contrôle de FORMAT des champs (ProduitValidator) ; les règles MÉTIER
 * (produit déjà vendu...) sont dans le service.
 */
@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String FORMULAIRE = "/WEB-INF/views/produits/form.jsp";

    @EJB
    private CatalogueService catalogue;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "new":
                ouvrirFormulaire(req, resp, new Produit());
                break;
            case "edit":
                Optional<Produit> existant = chercher(req.getParameter("id"));
                if (existant.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ce produit n'existe pas.");
                } else {
                    ouvrirFormulaire(req, resp, existant.get());
                }
                break;
            default:
                req.setAttribute("produits", catalogue.lister(req.getParameter("q"), req.getParameter("tri")));
                req.getRequestDispatcher(LISTE).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if ("delete".equals(req.getParameter("action"))) {
            supprimer(req);
        } else if (!enregistrer(req, resp)) {
            return;   // formulaire ré-affiché (forward)
        }

        // Pattern PRG : après un POST, on redirige vers la liste
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private void supprimer(HttpServletRequest req) {
        Long id = Flash.convertirLong(req.getParameter("id"));
        if (id == null) {
            Flash.erreur(req, "Identifiant de produit invalide.");
            return;
        }
        try {
            String nom = catalogue.trouver(id).map(Produit::getNom).orElse("?");
            catalogue.supprimer(id);
            Flash.succes(req, "Le produit « " + nom + " » a été supprimé.");
        } catch (RegleMetierException e) {
            Flash.erreur(req, e.getMessage());          // ex. : produit déjà vendu
        }
    }

    /** @return true si le traitement est terminé (redirection à faire), false si le formulaire est ré-affiché. */
    private boolean enregistrer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = null;
        String idTexte = req.getParameter("id");
        if (idTexte != null && !idTexte.isBlank()) {
            id = Flash.convertirLong(idTexte);
            if (id == null) {
                Flash.erreur(req, "Identifiant de produit invalide.");
                return true;
            }
        }

        // Contrôle de format (champs obligatoires, nombres valides) : reste dans le contrôleur
        ProduitValidator validation = new ProduitValidator(id,
                req.getParameter("nom"), req.getParameter("description"),
                req.getParameter("prix"), req.getParameter("stock"));

        if (!validation.estValide()) {
            req.setAttribute("erreurs", validation.getErreurs());
            ouvrirFormulaire(req, resp, validation.getProduit());
            return false;
        }

        try {
            Produit produit = catalogue.enregistrer(validation.getProduit());
            Flash.succes(req, id == null
                    ? "Le produit « " + produit.getNom() + " » a été créé (n° " + produit.getId() + ")."
                    : "Le produit « " + produit.getNom() + " » a été mis à jour.");
        } catch (RegleMetierException e) {
            Flash.erreur(req, e.getMessage());
        }
        return true;
    }

    private void ouvrirFormulaire(HttpServletRequest req, HttpServletResponse resp, Produit p)
            throws ServletException, IOException {
        req.setAttribute("produit", p);
        req.getRequestDispatcher(FORMULAIRE).forward(req, resp);
    }

    private Optional<Produit> chercher(String idTexte) {
        Long id = Flash.convertirLong(idTexte);
        return id == null ? Optional.empty() : catalogue.trouver(id);
    }
}
